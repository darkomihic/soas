package com.soas.users.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soas.lib.dto.UserDto;
import com.soas.lib.dto.UserRequest;
import com.soas.lib.proxy.BankAccountProxy;
import com.soas.lib.proxy.CryptoWalletProxy;
import com.soas.lib.security.Caller;
import com.soas.lib.security.Role;
import com.soas.users.model.User;
import com.soas.users.repository.UserRepository;
import com.soas.util.exception.BadRequestException;
import com.soas.util.exception.ConflictException;
import com.soas.util.exception.ForbiddenException;
import com.soas.util.exception.NotFoundException;
import com.soas.util.exception.UnauthorizedException;

@Service
public class UserService {
    
    private final UserRepository repo;
    private final BankAccountProxy bankAccountProxy;
    private final CryptoWalletProxy cryptoWalletProxy;
    private final PasswordEncoder encoder;

    public UserService(UserRepository repo, BankAccountProxy bankAccountProxy, CryptoWalletProxy cryptoWalletProxy, PasswordEncoder encoder)
    {
        this.repo = repo;
        this.bankAccountProxy = bankAccountProxy;
        this.cryptoWalletProxy = cryptoWalletProxy;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<UserDto> findAll(Caller caller) {

        if(caller.is(Role.ADMIN) || caller.is(Role.OWNER))
        {
            return repo.findAll().stream().map(this::toDto).toList();
        }
        else {
            throw new ForbiddenException("You are not allowed to see the users");
        }

    }

    @Transactional(readOnly = true)
    public UserDto findByEmail(String email)
    {
        return toDto(load(email));
    }

    @Transactional(readOnly = true)
    public UserDto findByEmail(String email, Caller caller)
    {
        if (!caller.is(Role.OWNER) && !caller.is(Role.ADMIN)) {
            throw new ForbiddenException("You don't have permission to see users");
        }
        return toDto(load(email));
    }

    @Transactional
    public UserDto createUser(UserRequest request, Caller caller)
    {

        if (!caller.is(Role.OWNER) && !caller.is(Role.ADMIN)) {
            throw new ForbiddenException("You don't have permission to create users");
        }
        if (caller.is(Role.ADMIN) && request.role() != Role.USER) {
            throw new ForbiddenException("An ADMIN may only create users with role USER");
        }

        // obrisi komentar ako odlucis da admin moze da kreira druge admine
        /*if (caller.is(Role.ADMIN) && request.role() == Role.OWNER) {
            throw new ForbiddenException("You don't have permission to create this user");
        }*/

        if (request.role() == Role.OWNER && repo.existsByRole(Role.OWNER)) {
            throw new ConflictException("This user can't be created");
        }
        String normalizedEmail = normalizeEmail(request.email());
        if(repo.existsByEmail(normalizedEmail) == true){
            throw new ConflictException("User with email " + normalizedEmail + " already exists.");
        }
        User saved = repo.save(new User(normalizedEmail, encoder.encode(request.password()), request.role()));
        if (saved.getRole() == Role.USER) {
        bankAccountProxy.createDefault(saved.getEmail());
        cryptoWalletProxy.createDefault(saved.getEmail());
        }
        return toDto(saved);
    }

    @Transactional
    public void deleteUser(String email, Caller caller)
    {
        // ako ce admin da brise usera onda ovde dodati i Role.ADMIN == false

        if(caller.is(Role.OWNER)==false){
            throw new ForbiddenException("Only an OWNER is allowed to delete users");
        }

        String normalizedEmail = normalizeEmail(email);
        User user = load(normalizedEmail);
        if (user.getRole() == Role.OWNER) {
            throw new ForbiddenException("You don't have permission to delete this user");
        }

        bankAccountProxy.deleteByEmail(normalizedEmail);
        cryptoWalletProxy.deleteByEmail(normalizedEmail);
        repo.delete(user);
    }

    @Transactional
    public UserDto updateUser(String email, UserRequest request, Caller caller)
    {
        
        if((caller.is(Role.OWNER) == false) && (caller.is(Role.ADMIN) == false))
            {
                throw new ForbiddenException("You aren't allowed to update an user.");
            }
            User user = load(email);
            if (caller.is(Role.ADMIN) && user.getRole() != Role.USER) {
                throw new ForbiddenException("You don't have permission to update this user");
            }
            if (caller.is(Role.ADMIN) && request.role() != Role.USER) {
                throw new ForbiddenException("You don't have permission to update this user");
            }

            // obrisi komentar ako odlucis da admin moze da kreira druge admine
            /*if (caller.is(Role.ADMIN) && request.role() == Role.OWNER) {
                throw new ForbiddenException("You don't have permission to update this user");
            }*/

            if (request.role() == Role.OWNER && user.getRole() != Role.OWNER && repo.existsByRole(Role.OWNER)) {
                throw new ConflictException("This user can't be updated");
            }

        String normalizedEmail = normalizeEmail(email);

        Role oldRole = user.getRole();
        Role newRole = request.role();

        if (oldRole == Role.USER && newRole != Role.USER) {
            bankAccountProxy.deleteByEmail(user.getEmail());
            cryptoWalletProxy.deleteByEmail(user.getEmail());
        }
        if (oldRole != Role.USER && newRole == Role.USER) {
            bankAccountProxy.createDefault(user.getEmail());
            cryptoWalletProxy.createDefault(user.getEmail());
        }



        user.setPassword(encoder.encode(request.password()));
        user.setRole(request.role());


        return toDto(user);
    }


    @Transactional(readOnly = true)
    public UserDto authenticate(String email, String password)
    {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            throw new UnauthorizedException("Invalid email or password");
        }

        User user = repo.findByEmail(email.trim().toLowerCase()).orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!encoder.matches(password, user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return toDto(user);
    }

    private UserDto toDto(User entity) {
        return new UserDto(entity.getId(), entity.getEmail(), entity.getRole());
    }

    private User load(String email) {
        String normalized = normalizeEmail(email);

        return repo.findByEmail(normalized)
                .orElseThrow(() -> new NotFoundException("No user for " + normalized));
    }

    static String normalizeEmail(String email) {
    if (email == null || email.isBlank() || !email.contains("@")) {
        throw new BadRequestException("A valid email is required");
    }
    return email.trim().toLowerCase();
    }
}
