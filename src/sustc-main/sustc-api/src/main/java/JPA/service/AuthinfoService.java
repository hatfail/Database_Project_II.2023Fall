package JPA.service;

import JPA.repository.AuthinfoRepository;
import io.sustc.dto.AuthInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthinfoService {
    private final AuthinfoRepository auth;
    @Autowired
    public AuthinfoService (AuthinfoRepository auth) {
        this.auth = auth;
    }
    public AuthInfo save(AuthInfo authInfo) {
        return auth.save(authInfo);
    }
    public AuthInfo findById(AuthInfo authInfo) {
        return null;
    }
}
