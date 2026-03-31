package model;

import jakarta.persistence.*;
import lombok.Data;

import java.sql.Date;

@Entity
@Table(name = "subscriptions")
@Data
public class Subscription {

    @EmbeddedId
    private SubscriptionKey id;

    @Column(name = "subscription_date")
    private Date subscriptionDate;

    @ManyToOne
    @MapsId("studentId")
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne
    @MapsId("courseId")
    @JoinColumn(name = "course_id")
    private Course course;
}
