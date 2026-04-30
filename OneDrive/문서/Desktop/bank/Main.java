package bank;

import java.util.Scanner;
import java.sql.*;
class Person {
   protected int customer_id;
   protected String name;
   protected String address;
   protected String city;
   protected long pincode;
   protected   long phoneno;
   protected double balance;
}
class Customers extends Person {


    DataBase db = new DataBase();

    public void CreateAccount(int customer_id, String name, String address, String city, long pincode, long phoneno) {
        this.customer_id = customer_id;
        this.name = name;
        this.address = address;
        this.city = city;
        this.pincode = pincode;
        this.phoneno = phoneno;
        this.balance = 0;

        db.AddUser(customer_id, name, address, city, pincode, phoneno);
        System.out.println("Account Created Successfully");
    }

    public void UpdateAccount(int customer_id, String name, String address, String city, long pincode, long phoneno) {
        this.customer_id = customer_id;
        this.name = name;
        this.address = address;
        this.city = city;
        this.pincode = pincode;
        this.phoneno = phoneno;

        db.update_data(customer_id, name, address, city, pincode, phoneno);
        System.out.println("Account Updated Successfully");
    }

    public void deposit(int customer_id, double amount) {
        double curr_Bal = db.getBalance(customer_id);
        
        curr_Bal +=amount;
        db.deposit_update(customer_id, curr_Bal);
        System.out.println("Deposited Successfully");
        System.out.println("Current Balance: " + curr_Bal);
        
    }

    public void viewAcc(int customer_id) {
        db.viewAcc(customer_id);
    }

    public void withdraw(int cus_id, double amount) {

        double currentBalance = db.getBalance(cus_id);

        if (amount <= currentBalance) {

            currentBalance -= amount;

            db.WithdrawUpdate(cus_id, currentBalance);

            System.out.println("Withdraw Successful");
            System.out.println("Current Balance: " + currentBalance);

        } else {
            System.out.println("Insufficient Balance");
        }
    }
}

class DataBase  {

    public void AddUser(int customer_id, String name, String address, String city, long pincode, long phoneno) {

        int initial_bal = 0;
        String url = "jdbc:sqlite:Bank.db";

        try {
            Connection con = DriverManager.getConnection(url);

            String sql = "CREATE TABLE IF NOT EXISTS bank_customers ("
                    + "customer_id INT PRIMARY KEY,"
                    + "name VARCHAR(100) NOT NULL,"
                    + "address VARCHAR(255) NOT NULL,"
                    + "city VARCHAR(100) NOT NULL,"
                    + "pincode BIGINT NOT NULL,"
                    + "phoneno BIGINT NOT NULL,"
                    + "balance DOUBLE DEFAULT 0"
                    + ");";

            PreparedStatement ps = con.prepareStatement(sql);
            int rs = ps.executeUpdate();

            System.out.println("Table Created " + rs);

            String sql1 = "INSERT INTO bank_customers "
                    + "(customer_id, name, address, city, pincode, phoneno, balance) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?);";

            PreparedStatement ps1 = con.prepareStatement(sql1);

            ps1.setInt(1, customer_id);
            ps1.setString(2, name);
            ps1.setString(3, address);
            ps1.setString(4, city);
            ps1.setLong(5, pincode);
            ps1.setLong(6, phoneno);
            ps1.setDouble(7, initial_bal);

            int rs1 = ps1.executeUpdate();

            System.out.println("Inserted Successfully " + rs1);

        
            ps1.close();
            con.close();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

  
    }

    public void update_data(int customer_id, String name, String address, String city, long pincode, long phoneno) {

        String url = "jdbc:sqlite:Bank.db";

        try {
            Connection con = DriverManager.getConnection(url);

            String sql2 = "UPDATE bank_customers "
                    + "SET "
                    + "name = ?, "
                    + "address = ?, "
                    + "city = ?, "
                    + "pincode = ?, "
                    + "phoneno = ? "
                    + "WHERE customer_id = ?;";

            PreparedStatement ps3 = con.prepareStatement(sql2);

            ps3.setString(1, name);
            ps3.setString(2, address);
            ps3.setString(3, city);
            ps3.setLong(4, pincode);
            ps3.setLong(5, phoneno);
            ps3.setInt(6, customer_id);

            int res3 = ps3.executeUpdate();

            System.out.println("Updated Successfully " + res3);

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void deposit_update(int customer_id, double balance) {

        String url = "jdbc:sqlite:Bank.db";

        try {
            Connection con = DriverManager.getConnection(url);

            String sql = "UPDATE bank_customers SET balance = ? WHERE customer_id = ?";

            PreparedStatement ps4 = con.prepareStatement(sql);

            ps4.setDouble(1, balance);
            ps4.setInt(2, customer_id);

            int res = ps4.executeUpdate();

            System.out.println("Balance Updated " + res);
            
            con.close();
            ps4.close();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void viewAcc(int customer_id) {

        String url = "jdbc:sqlite:Bank.db";

        try {
            Connection con = DriverManager.getConnection(url);

            String sql = "SELECT * FROM bank_customers WHERE customer_id=?";

            PreparedStatement ps4 = con.prepareStatement(sql);

            ps4.setInt(1, customer_id);

            ResultSet rs = ps4.executeQuery();

            while (rs.next()) {
                System.out.println("Customer ID: " + rs.getInt("customer_id"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Address: " + rs.getString("address"));
                System.out.println("City: " + rs.getString("city"));
                System.out.println("Pincode: " + rs.getLong("pincode"));
                System.out.println("Phone No: " + rs.getLong("phoneno"));
                System.out.println("Balance: " + rs.getDouble("balance"));
            }

            con.close();
            ps4.close();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public double getBalance(int cust_id) {

        double balance = 0;
        String url = "jdbc:sqlite:Bank.db";

        try {
            Connection con = DriverManager.getConnection(url);

            String sql = "SELECT balance FROM bank_customers WHERE customer_id=?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, cust_id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                balance = rs.getDouble("balance");
            }

            con.close();
            ps.close();
        }
        
        catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return balance;
    }


    public void WithdrawUpdate(int cus_id, double Bal) {
        String url = "jdbc:sqlite:Bank.db";

        try {
            Connection con = DriverManager.getConnection(url);

            String sql = "UPDATE bank_customers SET balance=? WHERE customer_id=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setDouble(1, Bal);
            ps.setInt(2, cus_id);

            int update = ps.executeUpdate();

            System.out.println("Balance Updated Successfully");

            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
    
    public ResultSet CustomerData(int cust_id)
    {
    	String url = "jdbc:sqlite:Bank.db";
    	
    	try {
    		Connection con = DriverManager.getConnection(url);
    		
    		String sql = "SELECT *FROM bank_customers WHERE customer_id=?";
    		
    		PreparedStatement ps = con.prepareStatement(sql);
    		
    		ps.setInt(1, cust_id);
    		
    		return ps.executeQuery();
    	}
    	catch (Exception e)
    	{
    		System.out.println(e.getMessage());
    	}
    	return null;
    }
}
public  class Main  {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        DataBase db = new DataBase();
        Customers cus = new Customers();
while (true) {
        System.out.println("Enter Choice");
        System.out.println("1.Create Account");
        System.out.println("2.Update Account");
        System.out.println("3.View Account");
        System.out.println("4.Deposit Money");
        System.out.println("5.Withdraw Money");
        System.out.println("6. Exit");
        System.out.println("Enter your choice");

        int choice = sc.nextInt();

        switch (choice) {

            case 1:

                System.out.println("Enter Customer_id");
                int customer_id = sc.nextInt();
                sc.nextLine();

                System.out.println("Enter name");
                String name = sc.nextLine();

                System.out.println("Enter Address");
                String address = sc.nextLine();

                System.out.println("Enter city");
                String city = sc.nextLine();

                System.out.println("Enter Pincode");
                long pincode = sc.nextLong();

                System.out.println("Enter PHNO");
                long phno = sc.nextLong();

                cus.CreateAccount(customer_id, name, address, city, pincode, phno);

                break;

            case 2:

                System.out.println("Enter Customer_id");
                int customer_id1 = sc.nextInt();
                sc.nextLine();
                
                String name1 = "";
                String address1 = "";
                String city1 = "";
                long pincode1 = 0;
                long phno1 = 0;
                
                ResultSet rs = db.CustomerData(customer_id1);
                try {
                if (rs.next())
                {
                name1 = rs.getString("name");
                address1 = rs.getString("address");
                city1 = rs.getString("city");
                pincode1 = rs.getLong("pincode");
                 phno1 = rs.getLong("phoneno");
                }
                }
                
                catch(Exception e)
                {
                	System.out.println(e.getMessage());
                }
                System.out.println("Select what you want to Update");
                System.out.println("1. Name");
                System.out.println("2. Address");
                System.out.println("3. City");
                System.out.println("4. Pincode");
                System.out.println("5. Phone No");

                int updateChoice = sc.nextInt();
                sc.nextLine();

                switch (updateChoice) {

                    case 1:
                        System.out.println("Enter New Name");
                        name1 = sc.nextLine();
                        break;

                    case 2:
                        System.out.println("Enter New Address");
                        address1 = sc.nextLine();
                        break;

                    case 3:
                        System.out.println("Enter New City");
                        city1 = sc.nextLine();
                        break;

                    case 4:
                        System.out.println("Enter New Pincode");
                        pincode1 = sc.nextLong();
                        break;

                    case 5:
                        System.out.println("Enter New Phone Number");
                        phno1 = sc.nextLong();
                        break;

                    default:
                        System.out.println("Invalid Choice");
                        break;
                }

                cus.UpdateAccount(customer_id1, name1, address1, city1, pincode1, phno1);

                break;

            case 3:

                System.out.println("Enter Your Customer Id to view Account");
                int accno = sc.nextInt();

                cus.viewAcc(accno);

                break;

            case 4:

                System.out.println("Enter Customer_id");
                int cust_id = sc.nextInt();

                System.out.println("Enter money how much you want to deposit");
                double money = sc.nextDouble();

                cus.deposit(cust_id, money);
                

                break;

            case 5:

                System.out.println("Enter Customer_id");
                int cus_id = sc.nextInt();

                System.out.println("Enter how much money you want to withdraw");
                double withdrawMoney = sc.nextDouble();

                cus.withdraw(cus_id, withdrawMoney);

                break;
            case 6:
            	System.out.println("Thank You");
            	System.exit(0);
            default:
                System.out.println("Choose correct choice");
                break;
        
        }
    
}
    }
}