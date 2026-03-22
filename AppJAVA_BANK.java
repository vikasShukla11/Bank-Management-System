import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
import java.sql.SQLException;

public class App {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/BANK";
    private static final String password = "Your_Password";
    private static final String username = "root";

    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection(URL, username, password);
            Scanner sc = new Scanner(System.in);
            System.out.println("Enter your Account Number: ");
            int acc_no1 = sc.nextInt();
            System.out.println("enter your password: ");
            int Password = sc.nextInt();
            String Query = "SELECT PassWord FROM Bank Where Acc_no = ?";

            PreparedStatement ps = conn.prepareStatement(Query);
            ps.setInt(1, acc_no1);
            ResultSet rs = ps.executeQuery();
            int pass = 0;

            if (rs.next()) {
                pass = rs.getInt("PassWord");
            } else {
                System.out.println("Account not found");
                return;
            }

            if (Password == pass) {
                while (true) {

                    System.out.println("\nEnter Number ----");
                    System.out.println("1: Transfer Money");
                    System.out.println("2: Withdraw");
                    System.out.println("3: Deposit");
                    System.out.println("4: Check Balance Sheet");
                    System.out.println("5: Exit");
                    int choice = sc.nextInt();
                    switch (choice) {
                        case 1 -> {
                            System.out.println("Enter Second person Account Number");
                            int acc_no2 = sc.nextInt();
                            System.out.println("Enter Amount to Transfer");
                            double moneyy = sc.nextDouble();
                            Transfer(acc_no1, moneyy, acc_no2, conn);

                        }

                        case 2 -> {
                            System.out.print("Enter amount: ");
                            double amt = sc.nextDouble();
                            Withdraw(acc_no1, amt, conn);

                        }

                        case 3 -> {
                            System.out.print("Enter amount: ");
                            double amtt = sc.nextDouble();
                            Deposit(acc_no1, amtt, conn);

                        }

                        case 4 -> {

                            BalanceSheet(acc_no1, conn);

                        }

                        case 5 -> {
                            System.out.println("Exiting----");
                            sc.close();
                            return;
                        }

                        default -> System.out.println("Invalid choice try again");

                    }

                }
            } else {
                System.out.println("Wrong Password");

            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
    

    // BALANCE SHEET SHOWING METHOD---->


    static void BalanceSheet(int acc_no_1, Connection conn) {
        try {

            String query = "SELECT Acc_no, Name, balance FROM Bank WHERE Acc_no = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, acc_no_1);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int Account_Number = rs.getInt("Acc_no");
                        String Name = rs.getString("Name");
                        double Amount = rs.getDouble("balance");
                        System.out.println("--------------Account Details---------------");
                        System.out.println("  your Account number: " + Account_Number);
                        System.out.println("  your name: " + Name);
                        System.out.println("  your Amount: " + Amount);

                    } else {
                        System.out.println("Account not found");

                    }
                }
            }

        } catch (SQLException e) {

            System.out.println("Error fetching balance sheet" + e.getMessage());
        }

    }


    // DEPOSIT METHOD---->



    static void Deposit(int acc_no_1, double money, Connection conn) {
        try {
            conn.setAutoCommit(false);

            String query = "UPDATE Bank SET balance =  balance +? WHERE Acc_no  = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setDouble(1, money);
                ps.setInt(2, acc_no_1);
                int row = ps.executeUpdate();
                if (row > 0) {
                    conn.commit();
                    System.out.println("Deposit is done!");
                } else {
                    conn.rollback();
                }
            }

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ee) {
                System.out.println(ee.getMessage());
            }
            System.out.println(e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }


       // WITHDRAW METHOD--->



    static void Withdraw(int acc_no_1, double money, Connection conn) {
        try {
            conn.setAutoCommit(false);
            if (!checkBalance(acc_no_1, money, conn)) {
                conn.rollback();
                return;
            }
            String query = "UPDATE Bank SET balance = balance -? WHERE Acc_no  = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setDouble(1, money);
                ps.setInt(2, acc_no_1);
                int row = ps.executeUpdate();
                if (row > 0) {
                    conn.commit();
                    System.out.println("Withdraw is done!");
                } else {
                    conn.rollback();
                    System.out.println("Withdraw faild");
                }
            }

        } catch (Exception e) {
            try {
                conn.rollback();
            } catch (Exception ee) {
                System.out.println("Rollback  error " + ee.getMessage());
            }
            System.out.println(e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);

            } catch (SQLException e) {
                System.out.println(e.getMessage());

            }
        }
    }


    // TRANSFER METHOD --->



    static void Transfer(int acc_no_1, double money, int acc_no_2, Connection conn) {
        String query1 = "UPDATE Bank SET balance  =  balance - ? WHERE Acc_no = ?";
        String query2 = "UPDATE Bank SET balance  =  balance + ? WHERE Acc_no = ?";
        try (PreparedStatement ps1 = conn.prepareStatement(query1);
                PreparedStatement ps2 = conn.prepareStatement(query2);) {
            conn.setAutoCommit(false);
            if (!checkBalance(acc_no_1, money, conn)) {
                System.out.println("Insufficient balance");
                conn.rollback();
                return;
            }
            if (!accountExists(acc_no_2, conn)) {
                System.out.println("Receiver account not found");
                conn.rollback();
                return;
            }

            ps1.setDouble(1, money);
            ps1.setInt(2, acc_no_1);
            ps2.setDouble(1, money);
            ps2.setInt(2, acc_no_2);
            int row1 = ps1.executeUpdate();
            int row2 = ps2.executeUpdate();
            if (row1 > 0 && row2 > 0) {
                conn.commit();
                System.out.println("Transfer is done!");
            } else {
                conn.rollback();
                System.out.println("Transfer failed");
            }

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (Exception ee) {
                System.out.println(ee.getMessage());
            }
            System.out.println(e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }

    }


    // BALANCE CHECK METHOD--->   



    static boolean checkBalance(int acc_no, double money, Connection conn) {

        String query = "SELECT balance FROM Bank WHERE Acc_no =? ";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, acc_no);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double Balance = rs.getDouble("balance");
                    if (Balance >= money) {
                        return true;
                    } else {
                        System.out.println("Insufficient balance");
                        return false;
                    }
                } else {
                    System.out.println("Account not found");
                    return false;
                }

            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;

    }

    static boolean accountExists(int acc_no, Connection conn) {
        String q = "SELECT 1 FROM Bank WHERE Acc_no = ?";
        try (PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setInt(1, acc_no);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (Exception e) {
            return false;
        }
    }

}
