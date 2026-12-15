package murach.business;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;

@Entity
@Immutable
@Subselect("""
        select email, first_name, last_name
        from (values
            ('do.vinh@example.com', 'Vinh', 'Do'),
            ('nguyen.viet@example.com', 'Viet', 'Nguyen')
        ) as chapter12_examples(email, first_name, last_name)
        """)
public class DemoSubscriber {
    @Id
    private String email;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    protected DemoSubscriber() {
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }
}
