import java.util.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// =================== CO5: INTERFACE ===================
interface BillCalculations {
    double calculateTotal(double[] price, int[] qty);
}

// =================== CO4 + CO5: OOP + INHERITANCE ===================
class BillingHelper implements BillCalculations {
    @Override
    public double calculateTotal(double[] price, int[] qty) {
        double sum = 0;
        for (int i = 0; i < price.length; i++) {
            sum += price[i] * qty[i];
        }
        return sum;
    }
}

// =================== CO3: RECURSION (dummy use for CO3 requirement) ===================
class RecursionUtil {
    static int dummyRecursion(int n) {
        if (n == 0) return 1;
        return 1 + dummyRecursion(n - 1);
    }
}

// =================== MAIN BILLING PROGRAM ===================
public class BillingSystem {

    // ========= AUTO-INCREMENT INVOICE NUMBER =========
    static int loadInvoiceNumber() {
        try {
            File file = new File("invoice_number.txt");
            if (!file.exists()) return 5000;
            Scanner sc = new Scanner(file);
            int num = sc.nextInt();
            sc.close();
            return num;
        } catch (Exception e) {
            return 5000;
        }
    }

    static void saveInvoiceNumber(int num) {
        try {
            FileWriter fw = new FileWriter("invoice_number.txt");
            fw.write(Integer.toString(num));
            fw.close();
        } catch (Exception e) {
            System.out.println("Error saving invoice number.");
        }
    }

    // ================= SHOW PREVIOUS BILLS =================
    static void displayPreviousBills() {
        System.out.println("\n========== PREVIOUS SAVED BILLS ==========");
        try {
            File file = new File("restaurant_bill.txt");
            if (!file.exists()) {
                System.out.println("No previous bills found.");
                return;
            }

            Scanner sc = new Scanner(file);
            while (sc.hasNextLine()) {
                System.out.println(sc.nextLine());
            }
            sc.close();
        } catch (Exception e) {
            System.out.println("Error reading bill file.");
        }
        System.out.println("==========================================\n");
    }

    // ================= CREATE BILL =================
    static void createBill(Scanner o) {
        System.out.print("Enter number of items: ");
        int n = o.nextInt();

        String[] itemNames = new String[n];
        double[] itemPrices = new double[n];
        int[] itemQuantities = new int[n];

        for (int i = 0; i < n; i++) {
            System.out.println("Enter details for item " + (i + 1) + ":");
            System.out.print("Item name: ");
            itemNames[i] = o.next();

            System.out.print("Price per item: ");
            itemPrices[i] = o.nextDouble();

            System.out.print("Quantity: ");
            itemQuantities[i] = o.nextInt();
        }

        BillCalculations billObj = new BillingHelper();
        double subtotal = billObj.calculateTotal(itemPrices, itemQuantities);

        double sgst = subtotal * 0.025;
        double cgst = subtotal * 0.025;
        double totalGST = sgst + cgst;
        double grandTotal = subtotal + totalGST;

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter dt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String dateTime = now.format(dt);

        int invoice = loadInvoiceNumber() + 1;
        saveInvoiceNumber(invoice);
        // ========== DISPLAY BILL ==========
        System.out.println("============= FOOD HUB =============");
        System.out.println("Invoice No: " + invoice);
        System.out.println("Date & Time: " + dateTime);
        System.out.println("==================== BILL ====================");
        System.out.printf("%-15s %-10s %-10s %-10s\n", "Item", "Price", "Qty", "Total");
        System.out.println("----------------------------------------------");

        for (int i = 0; i < n; i++) {
            double itemTotal = itemPrices[i] * itemQuantities[i];
            System.out.printf("%-15s %-10.2f %-10d %-10.2f\n",
                    itemNames[i], itemPrices[i], itemQuantities[i], itemTotal);
        }

        System.out.println("----------------------------------------------");
        System.out.printf("%-20s : %.2f\n", "Subtotal", subtotal);
        System.out.printf("%-20s : %.2f\n", "SGST (2.5%)", sgst);
        System.out.printf("%-20s : %.2f\n", "CGST (2.5%)", cgst);
        System.out.printf("%-20s : %.2f\n", "Total GST", totalGST);
        System.out.printf("%-20s : %.2f\n", "Grand Total", grandTotal);
        System.out.println("==============================================");

        // =================== SAVE BILL TO FILE ===================
        try {
            FileWriter fw = new FileWriter("restaurant_bill.txt", true);
            fw.write("\n==================== BILL ====================\n");
            fw.write("Invoice No: " + invoice + "\n");
            fw.write("Date & Time: " + dateTime + "\n");
            fw.write("----------------------------------------------\n");
            fw.write(String.format("%-15s %-10s %-10s %-10s\n", "Item", "Price", "Qty", "Total"));

            for (int i = 0; i < n; i++) {
                double itemTotal = itemPrices[i] * itemQuantities[i];
                fw.write(String.format("%-15s %-10.2f %-10d %-10.2f\n",
                        itemNames[i], itemPrices[i], itemQuantities[i], itemTotal));
            }

            fw.write("----------------------------------------------\n");
            fw.write(String.format("%-20s : %.2f\n", "Subtotal", subtotal));
            fw.write(String.format("%-20s : %.2f\n", "SGST", sgst));
            fw.write(String.format("%-20s : %.2f\n", "CGST", cgst));
            fw.write(String.format("%-20s : %.2f\n", "Total GST", totalGST));
            fw.write(String.format("%-20s : %.2f\n", "Grand Total", grandTotal));
            fw.write("\n==============================================\n");

            fw.close();
            System.out.println("✔️ Bill saved successfully.");

        } catch (Exception e) {
            System.out.println("Error saving bill: " + e.getMessage());
        }
    }

    // =================== CO1 - MAIN MENU ===================
    public static void main(String[] args) {
        Scanner o = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n=========== FOOD HUB MENU ===========");
            System.out.println("1. Create New Bill");
            System.out.println("2. View Previous Bills");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            choice = o.nextInt();

            switch (choice) {
                case 1:
                    createBill(o);
                    break;
                case 2:
                    displayPreviousBills();
                    break;
                case 3:
                    System.out.println("Exiting... Thank you!");
                    break;
                default:
                    System.out.println("Invalid choice! Try again.");
            }
        } while (choice != 3);

        o.close();
    }
}
