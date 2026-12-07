package hu.unideb.inf.allatkert.service.impl;

import hu.unideb.inf.allatkert.data.repository.FelhasznaloRepository;
import hu.unideb.inf.allatkert.service.UserService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final FelhasznaloRepository felhRepo;

    public UserServiceImpl(FelhasznaloRepository felhRepo) {
        this.felhRepo = felhRepo;
    }

    @Override
    public UserDetailsService getUserDetailsService() {
        return username -> felhRepo.findByFelhasznalonev(username)
                .orElseThrow(() -> new UsernameNotFoundException("Nincs ilyen felhasználó: " + username));
    }
}
