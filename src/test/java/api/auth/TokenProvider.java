package api.auth;

import api.config.Config;
import api.data.fixture.AuthFixture;
import api.dto.AuthResponse;

public class TokenProvider {
    private final AuthFixture authFixture = new AuthFixture();
    private String accessToken;

    public String getAccessToken(){
        if(accessToken == null) {
            accessToken = authFixture.auth(Config.get("admin.testEmail"), Config.get("admin.testPassword")).getAccessToken();
        }
        return accessToken;
    }
}
