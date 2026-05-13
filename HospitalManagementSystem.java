package HospitalManagementSystem;

import java.sql.*;
import java.util.Scanner;
import java.util.ArrayList;

public class HospitalManagementSystem {
    private static final String url= "jdbc:mysql://localhost:3306/hospital";
    private static final String username="root";
    private static final String password="rajiteju";
    static ArrayList<Patient> patients=new ArrayList<>();
    public static void main(String[] args){
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }catch(ClassNotFoundException e){
            e.printStackTrace();
        }
        Scanner scanner=new Scanner(System.in);
        try{
             Connection connection = DriverManager.getConnection(url, username, password);
            Patient patient=new Patient(connection, scanner);
            Doctor doctor=new Doctor(connection, scanner);
            while(true){
                System.out.println("HOSPITAL MANAGEMENT SYSTEM");
                System.out.println("1. Add Patient");
                System.out.println("2. View Patients");
                System.out.println("3. View Doctors");
                System.out.println("4. Book Appointment");
                System.out.println("5. Add Doctor");   // ✅ ADD THIS
                System.out.println("6. Clear Patients");
                System.out.println("7. Exit");         // shift exit
                System.out.println("Enter your choice: ");
                int choice=scanner.nextInt();
                switch(choice){
                    case 1:
                        //Add Patient
                        patient.addPatient();
                        System.out.println();
                        break;
                    case 2:
                        //View Patient
                        patient.viewPatient();
                        System.out.println();
                        break;
                    case 3:
                        //View Doctors
                        doctor.viewDoctors();
                        System.out.println();
                        break;
                    case 4:
                        //Book Appointment
                        bookAppointment(patient, doctor, connection, scanner);
                        System.out.println();
                        break;
                    case 5:
                        doctor.addDoctor();   // ✅ VERY IMPORTANT
                        break;
                    case 6:
                        String deleteAppointments = "DELETE FROM appointments";
                        PreparedStatement ps1 = connection.prepareStatement(deleteAppointments);
                        ps1.executeUpdate();

                        String deletePatients = "DELETE FROM patients";
                        PreparedStatement ps2 = connection.prepareStatement(deletePatients);
                        ps2.executeUpdate();

                        System.out.println("All patients and related appointments removed.");
                        break;
                    case 7:
                        System.out.println("Thank you");
                    default:
                        System.out.println("Enter valid choice!!!");
                        break;
                }
            }
        }
        catch(SQLException e){
            e.printStackTrace();
        }
    }
    public static void bookAppointment(Patient patient, Doctor doctor, Connection connection, Scanner scanner){
        System.out.println("Enter Patient Id: ");
        int patientId=scanner.nextInt();
        System.out.println("Enter Doctor Id: ");
        int doctorId=scanner.nextInt();
        System.out.println("Enter appointment date(YYYY-MM-DD): ");
        String appointmentDate=scanner.next();
        if(patient.getPatientById(patientId)&& doctor.getDoctorById(doctorId)){
            if(checkDoctorAvailability(doctorId, appointmentDate,connection)){
                String appointmentQuery="INSERT INTO appointments(patient_id, doctor_id, appointment_date)VALUES(?, ?, ?)";
                try{
                    PreparedStatement preparedStatement=connection.prepareStatement(appointmentQuery);
                    preparedStatement.setInt(1, patientId);
                    preparedStatement.setInt(2, doctorId);
                    preparedStatement.setString(3, appointmentDate);
                    int rowsAffected=preparedStatement.executeUpdate();
                    if(rowsAffected>0){
                        System.out.println("Appointment Booked!");
                    }else{
                        System.out.println("Failed to Book Appointment!");
                    }
                }catch(SQLException e){
                    e.printStackTrace();
                }
            }else{
                System.out.println("Doctor not available on this date!!");
            }
        }else{
            System.out.println("Either doctor or patien doesn't exist!!");
        }
    }
    public static boolean checkDoctorAvailability(int doctorId, String appointmentDate, Connection connection){
        String query="SELECT COUNT(*) FROM appointments WHERE doctor_id=? AND appointment_date=?";
        try{
            PreparedStatement preparedStatement= connection.prepareStatement(query);
            preparedStatement.setInt(1, doctorId);
            preparedStatement.setString(2, appointmentDate);
            ResultSet resultSet=preparedStatement.executeQuery();
            if(resultSet.next()){
                int count =resultSet.getInt(1);
                if(count==0){
                    return true;
                }else{
                    return false;
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
        return false;
    }

}
