package com.klef.fsad.exam;

import java.time.LocalDate;
import java.util.Scanner;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class ClientDemo {

    public static void main(String[] args) {
        Configuration configuration = new Configuration().configure();
        configuration.addAnnotatedClass(Hospital.class);

        try (SessionFactory sessionFactory = configuration.buildSessionFactory();
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Enter Hospital Name:");
            String name = scanner.nextLine();

            System.out.println("Enter Description:");
            String description = scanner.nextLine();

            System.out.println("Enter Date (YYYY-MM-DD):");
            LocalDate date = LocalDate.parse(scanner.nextLine());

            System.out.println("Enter Status:");
            String status = scanner.nextLine();

            Hospital hospital = new Hospital(name, description, date, status);
            int generatedId = insertHospital(sessionFactory, hospital);
            System.out.println("Record inserted successfully. Generated ID: " + generatedId);

            System.out.println("Enter ID to view the record:");
            int id = Integer.parseInt(scanner.nextLine());
            Hospital fetchedHospital = viewHospitalById(sessionFactory, id);

            if (fetchedHospital != null) {
                System.out.println("Hospital Record: " + fetchedHospital);
            } else {
                System.out.println("No hospital record found for ID: " + id);
            }
        }
    }

    private static int insertHospital(SessionFactory sessionFactory, Hospital hospital) {
        Transaction transaction = null;
        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();
            int generatedId = (Integer) session.save(hospital);
            transaction.commit();
            return generatedId;
        } catch (Exception exception) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw exception;
        }
    }

    private static Hospital viewHospitalById(SessionFactory sessionFactory, int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.get(Hospital.class, id);
        }
    }
}
