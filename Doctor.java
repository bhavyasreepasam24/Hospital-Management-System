package HospitalManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class Doctor {
    private Connection connection;
    private Scanner scanner;

    public Doctor(Connection connection, Scanner scanner){
        this.connection = connection;
        this.scanner = scanner;
    }

    // ✅ ADD DOCTOR
    public void addDoctor(){
        scanner.nextLine(); // clear buffer

        System.out.println("Enter Doctor Name: ");
        String name = scanner.nextLine();

        System.out.println("Enter Specialization: ");
        String specialization = scanner.nextLine();

        String query = "INSERT INTO doctors(name, specialization) VALUES (?, ?)";

        try{
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, specialization);

            int rows = ps.executeUpdate();

            if(rows > 0){
                System.out.println("Doctor added successfully!");
            } else {
                System.out.println("Failed to add doctor!");
            }

        } catch(SQLException e){
            e.printStackTrace();
        }
    }

    // ✅ VIEW DOCTORS
    public void viewDoctors(){
        String query="select * from doctors";
        try{
            PreparedStatement preparedStatement=connection.prepareStatement(query);
            ResultSet resultSet = preparedStatement.executeQuery();

            System.out.println("Doctors: ");
            System.out.println("+-----------+--------------------+------------------+");
            System.out.println("| Doctor Id | Name               | Specialization   |");
            System.out.println("+-----------+--------------------+------------------+");

            while(resultSet.next()){
                int id=resultSet.getInt("id");
                String name=resultSet.getString("name");
                String specialization=resultSet.getString("specialization");

                System.out.printf("| %-9s | %-18s | %-16s |\n",id, name, specialization);
                System.out.println("+-----------+--------------------+------------------+");
            }

        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    // ✅ CHECK DOCTOR EXISTS
    public boolean getDoctorById(int id){
        String query="SELECT * FROM doctors WHERE id=?";
        try{
            PreparedStatement preparedStatement= connection.prepareStatement(query);
            preparedStatement.setInt(1, id);
            ResultSet resultSet=preparedStatement.executeQuery();

            return resultSet.next();

        }catch(SQLException e){
            e.printStackTrace();
        }
        return false;
    }
}