package kfu.itis.springbot.bot.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("user_session")
public class UserSession {

    @Id
    @Column("id")
    private Long id;

    @Column("chat_id")
    private Long chatId;

    @Column("locale")
    private String locale;

    @Column("first_name")
    private String firstName;

    @Column("selected_expert_id")
    private String selectedExpertId;

    @Column("user_state")
    private UserState userState;

    @Column("is_promo_activated")
    private Boolean isPromoActivated;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getChatId() {
        return chatId;
    }

    public String getLocale() {
        return locale;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getSelectedExpertId() {
        return selectedExpertId;
    }

    public void setSelectedExpertId(String selectedExpertId) {
        this.selectedExpertId = selectedExpertId;
    }

    public UserState getUserState() {
        return userState;
    }

    public void setUserState(UserState userState) {
        this.userState = userState;
    }

    public Boolean getPromoActivated() {
        return isPromoActivated;
    }

    public void setPromoActivated(Boolean promoActivated) {
        isPromoActivated = promoActivated;
    }


}
