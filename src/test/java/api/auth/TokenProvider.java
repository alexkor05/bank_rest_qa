package api.auth;

import api.config.Config;
import api.data.fixture.AuthFixture;

public class TokenProvider {
    private final AuthFixture authFixture = new AuthFixture();
    private volatile String accessToken;

    public String getAccessToken(){
        if(accessToken == null) {
            synchronized (this) {
                if(accessToken == null) {
                    accessToken = authFixture.auth(
                            Config.get("admin.testEmail"),
                            Config.get("admin.testPassword")
                            )
                            .getAccessToken();
                }
            }
        }
        return accessToken;
    }
}
