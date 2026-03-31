import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;

public class Main {

    public static void main(String[] args) {

        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .configure("hibernate.cfg.xml").build();
        Metadata metadata = new MetadataSources(registry).getMetadataBuilder().build();
        SessionFactory sessionFactory = metadata.getSessionFactoryBuilder().build();

        Session session = sessionFactory.openSession();

        Transaction transaction = session.beginTransaction();

        String sql = "Insert into linkedpurchaselist(student_id, course_id) "
                + "select students.id, courses.id "
                + "from purchaselist "
                + "join courses "
                + "on courses.name = purchaselist.course_name "
                + "join students "
                + "on students.name = purchaselist.student_name;";

        session.createNativeQuery(sql).executeUpdate();


        transaction.commit();
        sessionFactory.close();
    }
}
