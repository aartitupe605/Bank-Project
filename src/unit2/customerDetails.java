package unit2;

import java.sql.*;
import java.util.Scanner;

public class customerDetails {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/bankdb"
        		+ "";
        String user = "root";        // your MySQL username
        String password = "root";    // your MySQL password

        Scanner sc = new Scanner(System.in);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url,user,password );
       
            System.out.println("Connected to MySQL Database!");

            int choice;
            do {
                System.out.println("\n======= BANK MENU =======");
                System.out.println("1. Insert Account");
                System.out.println("2. View All Accounts");
                System.out.println("3. Credit (Add) Amount");
                System.out.println("4. Debit (Subtract) Amount");
                System.out.println("5. Delete Account");
                System.out.println("6. Exit");
                System.out.print("Enter your choice: ");
                choice = sc.nextInt();

                switch (choice) {
                    case 1 : {
                        System.out.print("Enter Account Number: ");
                        int accNo = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter Account Holder Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Account Balance: ");
                        double balance = sc.nextDouble();

                        String insert = "INSERT INTO bank VALUES (?, ?, ?)";
                        PreparedStatement ps = con.prepareStatement(insert);
                        ps.setInt(1, accNo);
                        ps.setString(2, name);
                        ps.setDouble(3, balance);
                        ps.executeUpdate();
                        System.out.println(" Account inserted!");
                        break;
                    }

                    case 2 : {
                        ResultSet rs = con.createStatement().executeQuery("SELECT * FROM bank");
                        System.out.println("\nAccount_Number | Account_Holder | Account_Balance");
                        System.out.println("--------------------------------------------------");
                        while (rs.next())
                            System.out.println(rs.getInt(1)+" | "+rs.getString(2)+" | "+rs.getDouble(3));
                        break;
                    }

                    case 3 : {
                        System.out.print("Enter Account Number to Credit: ");
                        int accNo = sc.nextInt();
                        System.out.print("Enter Amount to Credit: ");
                        double amount = sc.nextDouble();
                        PreparedStatement ps = con.prepareStatement(
                                "UPDATE bank SET account_balance = account_balance + ? WHERE account_number = ?");
                        ps.setDouble(1, amount);
                        ps.setInt(2, accNo);
                        System.out.println(ps.executeUpdate()>0?" Credited!":" Account not found!");
                        break;
                    }

                    case 4 :{
                        System.out.print("Enter Account Number to Debit: ");
                        int accNo = sc.nextInt();
                        System.out.print("Enter Amount to Debit: ");
                        double amount = sc.nextDouble();

                        PreparedStatement check = con.prepareStatement("SELECT account_balance FROM bank WHERE account_number=?");
                        check.setInt(1, accNo);
                        ResultSet rs = check.executeQuery();
                        if(rs.next()){
                            double bal = rs.getDouble(1);
                            if(bal >= amount){
                                PreparedStatement ps = con.prepareStatement(
                                        "UPDATE bank SET account_balance = account_balance - ? WHERE account_number = ?");
                                ps.setDouble(1, amount);
                                ps.setInt(2, accNo);
                                ps.executeUpdate();
                                System.out.println(" Debited successfully!");
                            } else System.out.println(" Insufficient balance!");
                        } else System.out.println(" Account not found!");
                        break;
                    }

                    case 5 : {
                        System.out.print("Enter Account Number to Delete: ");
                        int accNo = sc.nextInt();
                        PreparedStatement ps = con.prepareStatement("DELETE FROM bank WHERE account_number=?");
                        ps.setInt(1, accNo);
                        System.out.println(ps.executeUpdate()>0?" Deleted!":" Account not found!");
                        break;
                    }

                    case 6 : System.out.println("Exiting...");
                    default : System.out.println(" Invalid choice!");
                }
            } while (choice != 6);

            con.close();
            sc.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


