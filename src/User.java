import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@ToString
@NoArgsConstructor

public class User {

        private Integer id;
        private String name;
        private String email;
        private String gender;

    public User(String name, String email, String gender) {
        this.name = name;
        this.email = email;
        this.gender = gender;
    }
}
