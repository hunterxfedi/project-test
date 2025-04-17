package tn.esprit.pidev4.User.DTO;

import lombok.*;

@Getter
@Setter

@NoArgsConstructor // ✅ Ajout du constructeur sans arguments
public class LoginResponse {
    private String accessToken;
    private String refreshToken;
    public LoginResponse(String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
