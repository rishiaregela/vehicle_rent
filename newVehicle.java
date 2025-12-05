import java.util.*;
import java.text.SimpleDateFormat;
import java.util.Date;

class Vehicle {
    String vehicleNum;
    String vehicleName;
    String vehicleType;
    int seats;
    double price;
    boolean isEV;

    Vehicle(String vehicleNum, String vehicleName, String vehicleType, int seats, double price, boolean isEV) {
        this.vehicleNum = vehicleNum;
        this.vehicleName = vehicleName;
        this.vehicleType = vehicleType;
        this.seats = seats;
        this.price = price;
        this.isEV = isEV;
    }

    public String getVehicleNumber() {
        return vehicleNum;
    }

    void displayDetails() {
        System.out.printf("\033[33m%-15s %-15s %-15s %-10d %-10.2f %-10s\033[0m%n", 
            vehicleNum, vehicleName, vehicleType, seats, price, isEV ? "EV" : "Non-EV");
    }
}

class RentedVehicle {
    Vehicle vehicle;
    String name;
    String aadhar;
    String license;
    String mobile;
    Date rentalDate;
    Date returnDueDate;

    RentedVehicle(Vehicle vehicle, String name, String aadhar, String license, 
                  String mobile, Date rentalDate, Date returnDueDate) {
        this.vehicle = vehicle;
        this.name = name;
        this.aadhar = aadhar;
        this.license = license;
        this.mobile = mobile;
        this.rentalDate = rentalDate;
        this.returnDueDate = returnDueDate;
    }
}

class Admin {
    private static final String DEFAULT_USERNAME = "admin";
    private static final String DEFAULT_PASSWORD = "admin123";
    private String username;
    private String password;

    public Admin() {
        this.username = DEFAULT_USERNAME;
        this.password = DEFAULT_PASSWORD;
    }

    boolean login(String enteredUsername, String enteredPassword) {
        return username.equals(enteredUsername) && password.equals(enteredPassword);
    }

    void adminMenu(RentalSystem rentalSystem) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter username: ");
        String enteredUsername = scanner.nextLine();
        System.out.print("Enter password: ");
        String enteredPassword = scanner.nextLine();
        
        int attempts = 0;
        while (!login(enteredUsername, enteredPassword)) {
            attempts++;
            if (attempts >= 3) {
                System.out.println("\033[31mToo many incorrect attempts. Forgot Password?\033[0m");
                System.out.println("1. Yes");
                System.out.println("2. No");
                int forgotChoice = scanner.nextInt();
                scanner.nextLine();
                
                if (forgotChoice == 1) {
                    while (true) {
                        System.out.print("Enter new password (less than 8 characters): ");
                        String newPassword = scanner.nextLine();
                        
                        if (newPassword.length() < 8) {
                            this.password = newPassword;
                            System.out.println("\033[32mPassword successfully updated!\033[0m");
                            System.out.print("Enter username: ");
                            enteredUsername = scanner.nextLine();
                            System.out.print("Enter new password: ");
                            enteredPassword = scanner.nextLine();
                            attempts = 0;
                            break;
                        } else {
                            System.out.println("\033[31mPassword must be less than 8 characters\033[0m");
                        }
                    }
                } else {
                    return;
                }
            } else {
                System.out.println("\033[31mInvalid username or password. Try again.\033[0m");
                System.out.print("Enter username: ");
                enteredUsername = scanner.nextLine();
                System.out.print("Enter password: ");
                enteredPassword = scanner.nextLine();
            }
        }
        while (true) {
            System.out.println("\033[36mAdmin Menu:\033[0m");
            System.out.println("1. View Vehicles List");
            System.out.println("2. Add Vehicle");
            System.out.println("3. Remove Vehicle");
            System.out.println("4. Logout");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    rentalSystem.displayVehicles();
                    break;
                
                case 2:
                    addVehicleProcess(rentalSystem, scanner);
                    break;

                case 3:
                    removeVehicleProcess(rentalSystem, scanner);
                    break;

                case 4:
                    return;

                default:
                    System.out.println("\033[31mInvalid selection\033[0m");
            }
        }
    }
    private void addVehicleProcess(RentalSystem rentalSystem, Scanner scanner) {
    String vehicleNum;
    boolean vehicleExists=false;
    do {
        System.out.print("Enter vehicle number: ");
        vehicleNum = scanner.nextLine();
        if (vehicleNum.length() != 4) {
            System.out.println("\033[31mVehicle number must be exactly 4 characters.\033[0m");
            continue;
        }
        
        final String checkVehicleNum = vehicleNum;
        vehicleExists = rentalSystem.vehicles.stream()
            .anyMatch(vi -> vi.vehicleNum.equalsIgnoreCase(checkVehicleNum));
        
        if (vehicleExists) {
            System.out.println("\033[31mVehicle number already exists. Please enter a new number.\033[0m");
        }
    } while (vehicleExists);

    System.out.print("Enter vehicle name: ");
    String vehicleName = scanner.nextLine();

    String vehicleType;
    while (true) {
        System.out.print("Enter vehicle Type (Car/Bike): ");
        vehicleType = scanner.nextLine();
        
        if (vehicleType.equalsIgnoreCase("Car") || vehicleType.equalsIgnoreCase("Bike")) {
            break;
        } else {
            System.out.println("\033[31mNot a valid Type. Please enter 'Car' or 'Bike'.\033[0m");
        }
    }

    int seats;
    if (vehicleType.equalsIgnoreCase("Car")) {
        while (true) {
            System.out.print("Enter seats (4-8 for Car): ");
            seats = scanner.nextInt();
            
            if (seats >= 4 && seats <= 8) {
                break;
            } else {
                System.out.println("\033[31mFor Cars, seats must be between 4 and 8.\033[0m");
            }
        }
    } else {
        System.out.print("Enter seats: ");
        seats = scanner.nextInt();
    }

    System.out.print("Enter price: ");
    double price = scanner.nextDouble();
    System.out.print("Is EV (true/false): ");
    boolean isEV = scanner.nextBoolean();
    scanner.nextLine();
    
    Vehicle vehicle = new Vehicle(vehicleNum, vehicleName, vehicleType, seats, price, isEV);
    rentalSystem.addVehicle(vehicle);
}


    private void removeVehicleProcess(RentalSystem rentalSystem, Scanner scanner) {
        System.out.print("Enter vehicle number to remove: ");
        String removeVehicleNum = scanner.nextLine();
        rentalSystem.removeVehicle(removeVehicleNum);
    }
}

class RentalSystem {
    List<Vehicle> vehicles = new ArrayList<>();
    List<RentedVehicle> rentedVehicles = new ArrayList<>();
    Scanner scanner = new Scanner(System.in);

    void welcomeMessage() {
        System.out.println("\033[5;1;34m--------------------------------------------------------------------------------------------------Welcome to CV Corp Rental System--------------------------------------------------------------------------------------------------\033[0m");
    }

    void mainMenu() {
        while (true) {
            System.out.println("\033[36mSelect an option:\033[0m");
            System.out.println("1. User");
            System.out.println("2. Admin");
            System.out.println("3. Exit");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    userMenu();
                    break;
                case 2:
                    adminMenu();
                    break;
                case 3:
                    System.out.println("\033[5;1;32mThanks for choosing CV Corp Rental System\033[0m");
                    return;
                default:
                    System.out.println("\033[31mInvalid selection\033[0m");
            }
        }
    }

    void userMenu() {
        while (true) {
            System.out.println("\033[36mSelect an option:\033[0m");
            System.out.println("1. Vehicle Rental");
            System.out.println("2. Vehicle Return");
            System.out.println("3. Back");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    vehicleRental();
                    break;
                case 2:
                    vehicleReturn();
                    break;
                case 3:
                    return;
                default:
                    System.out.println("\033[31mInvalid selection\033[0m");
            }
        }
    }

    void vehicleRental() {
        while (true) {
            System.out.println("Select an option:");
            System.out.println("1. Car");
            System.out.println("2. Bike");
            System.out.println("3. Back");
            
            int choice = scanner.nextInt();
            scanner.nextLine();
            
            switch (choice) {
                case 1:
                    rentVehicle("Car");
                    break;
                case 2:
                    rentVehicle("Bike");
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Invalid selection");
            }
        }
    }

        void rentVehicle(String type) {
    System.out.printf("%-15s %-15s %-15s %-10s %-10s %-10s%n", "Vehicle Num", "Vehicle Name", "Vehicle Type", "Seats", "Price", "EV/Non-EV");
    for (Vehicle vehicle : vehicles) {
        if (type.equalsIgnoreCase("Car") && vehicle.vehicleType.equalsIgnoreCase("Car") ||
            type.equalsIgnoreCase("Bike") && vehicle.vehicleType.equalsIgnoreCase("Bike")) {
            vehicle.displayDetails();
        }
    }
    System.out.println("Enter the vehicle number you want to rent:");
    String vehicleNum = scanner.nextLine();
    Vehicle selectedVehicle = null;
    for (Vehicle vehicle : vehicles) {
        if (vehicle.vehicleNum.equalsIgnoreCase(vehicleNum)) {
            selectedVehicle = vehicle;
            break;
        }
    }
    if (selectedVehicle == null) {
        System.out.println("Invalid vehicle number");
        return;
    }
    
    // Get user's name (Allow spaces in name)
    String name = "";
    int attempts = 0;
    while (attempts < 3) {
        System.out.println("Enter your name (up to 20 characters, alphabets and spaces only):");
        name = scanner.nextLine();
        boolean validName = true;
        for (int i = 0; i < name.length(); i++) {
            char ch = name.charAt(i);
            if (!(Character.isLetter(ch) || ch == ' ')) {
                validName = false;
                break;
            }
        }
        if (validName && name.length() <= 20) {
            break;
        } else {
            System.out.println("Invalid name. Please try again.");
            attempts++;
        }
    }
    if (attempts == 3) {
        System.out.println("Invalid name entered multiple times. Exiting.");
        return;
    }

    // Get user's Aadhar number
    String aadhar = "";
    attempts = 0;
    while (attempts < 3) {
        System.out.println("Enter your Aadhar number (12 digits):");
        aadhar = scanner.nextLine();
        boolean validAadhar = aadhar.length() == 12 && aadhar.chars().allMatch(Character::isDigit);
        if (validAadhar) {
            break;
        } else {
            System.out.println("Invalid Aadhar number. Please try again.");
            attempts++;
        }
    }
    if (attempts == 3) {
        System.out.println("Invalid Aadhar number entered multiple times. Exiting.");
        return;
    }

    String license = "";
    attempts = 0;
    while (attempts < 3) {
        System.out.println("Enter your Driving License number (15 alphanumeric characters):");
        license = scanner.nextLine();
        boolean validLicense = license.length() == 15 && license.chars().allMatch(ch -> Character.isLetterOrDigit(ch));
        if (validLicense) {
            break;
        } else {
            System.out.println("Invalid Driving License number. Please try again.");
            attempts++;
        }
    }
    if (attempts == 3) {
        System.out.println("Invalid Driving License number entered multiple times. Exiting.");
        return;
    }

    String mobile = "";
    attempts = 0;
    while (attempts < 3) {
        System.out.println("Enter your mobile number (10 digits):");
        mobile = scanner.nextLine();
        boolean validMobile = mobile.length() == 10 && mobile.chars().allMatch(Character::isDigit);
        if (validMobile) {
            break;
        } else {
            System.out.println("Invalid mobile number. Please try again.");
            attempts++;
        }
    }
    if (attempts == 3) {
        System.out.println("Invalid mobile number entered multiple times. Exiting.");
        return;
    }

    int days = 0;
    attempts = 0;
    while (attempts < 3) {
        System.out.print("Enter number of days (max 2 days): ");
        days = scanner.nextInt();
        scanner.nextLine();
        if (days <= 2) {
            break;
        } else {
            System.out.println("Sorry, invalid selection. Please try again.");
            attempts++;
        }
    }
    if (attempts == 3) {
        System.out.println("Invalid number of days entered multiple times. Exiting.");
        return;
    }
    
    System.out.print("Enter rental date and time (dd/MM/yyyy HH:mm): ");
    String rentalDateTimeStr = scanner.nextLine();
    Date rentalDate = null;
    attempts = 0;
    while (attempts < 3) {
        try {
            rentalDate = new SimpleDateFormat("dd/MM/yyyy HH:mm").parse(rentalDateTimeStr);
            break;
        } catch (Exception e) {
            System.out.println("Invalid date/time format. Please try again.");
            attempts++;
            if (attempts < 3) {
                rentalDateTimeStr = scanner.nextLine();
            }
        }
    }
    if (attempts == 3) {
        System.out.println("Invalid date/time format entered multiple times. Exiting.");
        return;
    }

    Calendar calendar = Calendar.getInstance();
    calendar.setTime(rentalDate);
    calendar.add(Calendar.DAY_OF_YEAR, days);
    Date returnDueDate = calendar.getTime();

    double amount = days * selectedVehicle.price;
    System.out.println("Select payment option: ");
    System.out.println("1. Full Payment");
    System.out.println("2. Advance Payment (10% of price)");
    int paymentOption = scanner.nextInt();
    double advance = paymentOption == 2 ? 0.1 * amount : amount;
    System.out.println("Select payment method: ");
System.out.println("1. Cash");
System.out.println("2. UPI");
int paymentMethod = scanner.nextInt();
scanner.nextLine();
if (paymentMethod == 2) {
    System.out.println("1. PhonePe");
    System.out.println("2. Paytm");
    int upiOption = scanner.nextInt();
    scanner.nextLine();

    String upiMobile = "";
    int attempts1 = 0;
    while (attempts1 < 2) {
        System.out.println("Enter mobile number (10 digits): ");
        upiMobile = scanner.nextLine();
        if (upiMobile.length() == 10 && upiMobile.chars().allMatch(Character::isDigit)) {
            System.out.println("Mobile number accepted.");
            break;
        } else {
            attempts1++;
            if (attempts1 < 2) {
                System.out.println("Invalid mobile number. Please enter a 10-digit mobile number.");
            } else {
                System.out.println("Invalid mobile number entered multiple times. Exiting.");
                return; 
            }
        }
    }

    System.out.println("Enter passcode: ");
    String passcode = scanner.nextLine();
}


    System.out.println("Transaction successful!");

    // Generate bill with dotted box structure
    String bill = String.format(
        "+-------------------------------+\n" +
        "|          Rental Bill          |\n" +
        "+-------------------------------+\n" +
        "| Name: %-23s |\n" +
        "| Vehicle No: %-15s   |\n" +
        "| Vehicle: %-20s |\n" +
        "| Date of Rent: %-16s|\n" +
        "| Amount: %-22.2f|\n" +
        "| Due Date: %-19s |\n" +
        "+-------------------------------+\n" +
        "|   Thank you for renting with  |\n" +
        "|            us!                |\n" +
        "+-------------------------------+",
        name, selectedVehicle.vehicleNum, selectedVehicle.vehicleName, 
        new SimpleDateFormat("dd/MM/yyyy HH:mm").format(rentalDate), 
        advance, new SimpleDateFormat("dd/MM/yyyy HH:mm").format(returnDueDate)
    );
    System.out.println(bill);

    rentedVehicles.add(new RentedVehicle(selectedVehicle, name, aadhar, license, mobile, rentalDate, returnDueDate));
    vehicles.remove(selectedVehicle);
}


       
void vehicleReturn() {
    System.out.print("Enter vehicle number: ");
    String vehicleNum = scanner.nextLine();

    RentedVehicle rentedVehicle = null;
    for (RentedVehicle rv : rentedVehicles) {
        if (rv.vehicle.vehicleNum.equalsIgnoreCase(vehicleNum)) {
            rentedVehicle = rv;
            break;
        }
    }

    if (rentedVehicle == null) {
        System.out.println("Vehicle not booked.");
        return;
    }

    System.out.print("Enter your name: ");
    String name = scanner.nextLine();
    System.out.print("Enter your mobile number: ");
    String mobile = scanner.nextLine();
    System.out.print("Enter current date and time (dd/MM/yyyy HH:mm): ");
    String currentTimeStr = scanner.nextLine();

    Date currentTime;
    try {
        currentTime = new SimpleDateFormat("dd/MM/yyyy HH:mm").parse(currentTimeStr);
    } catch (Exception e) {
        System.out.println("Invalid date/time format");
        return;
    }

    if (!rentedVehicle.name.equalsIgnoreCase(name) || !rentedVehicle.mobile.equals(mobile)) {
        System.out.println("Invalid details.");
        return;
    }

    rentedVehicles.remove(rentedVehicle);
    vehicles.add(rentedVehicle.vehicle);
    long diffInMillies = currentTime.getTime() - rentedVehicle.returnDueDate.getTime();
    long diffInHours = diffInMillies / (1000 * 60 * 60);

    double fine = 0;
    double normalCharge = rentedVehicle.vehicle.price;
    double totalAmount = normalCharge;

    if (diffInHours > 0) {
        fine = diffInHours * 100; 
        totalAmount += fine;
        System.out.println("You have exceeded the rental period by " + diffInHours + " hours. Fine: Rs. " + fine);

        System.out.println("Select payment method for fine: ");
        System.out.println("1. Cash");
        System.out.println("2. UPI");
        int paymentMethod = scanner.nextInt();
        scanner.nextLine();
        if (paymentMethod == 2) {
            System.out.println("1. PhonePe");
            System.out.println("2. Paytm");
            int upiOption = scanner.nextInt();
            scanner.nextLine();

            String upiMobile = "";
            int attempts1 = 0;
            while (attempts1 < 2) {
                System.out.println("Enter mobile number (10 digits): ");
                upiMobile = scanner.nextLine();
                if (upiMobile.length() == 10 && upiMobile.chars().allMatch(Character::isDigit)) {
                    System.out.println("Mobile number accepted.");
                    break;
                } else {
                    attempts1++;
                    if (attempts1 < 2) {
                        System.out.println("Invalid mobile number. Please enter a 10-digit mobile number.");
                    } else {
                        System.out.println("Invalid mobile number entered multiple times. Exiting.");
                        return;
                    }
                }
            }

            System.out.println("Enter passcode: ");
            String passcode = scanner.nextLine();
        }
        System.out.println("Transaction for fine successful!");
    }

    // Generate return confirmation with total amount
    String returnConfirmation = String.format(
        "+-------------------------------+\n" +
        "|        Return Confirmation    |\n" +
        "+-------------------------------+\n" +
        "| Name: %-23s |\n" +
        "| Vehicle Number: %-16s |\n" +   
        "| Vehicle: %-20s |\n" +
        "| Return Date: %-15s |\n" +
        "| Normal Charge: %-13.2f |\n" +   
        "| Fine: %-23.2f |\n" +
        "| Total Amount: %-17.2f |\n" +   
        "+-------------------------------+\n" +
        "|  Thank you for returning the  |\n" +
        "|         vehicle!              |\n" +
        "+-------------------------------+",
        name, rentedVehicle.vehicle.vehicleNum, rentedVehicle.vehicle.vehicleName, 
        new SimpleDateFormat("dd/MM/yyyy HH:mm").format(currentTime), normalCharge, fine, totalAmount
    );
    System.out.println(returnConfirmation);
}


    void adminMenu() {
        Admin admin = new Admin();
        admin.adminMenu(this);
    }

    void addVehicle(Vehicle vehicle) {
        vehicles.add(vehicle);
        System.out.println("Vehicle added successfully!");
    }

    void removeVehicle(String vehicleNum) {
        boolean removed = vehicles.removeIf(vehicle -> vehicle.vehicleNum.equalsIgnoreCase(vehicleNum));
        if (removed) {
            System.out.println("Vehicle removed successfully.");
        } else {
            System.out.println("Vehicle not found.");
        }
    }

    void displayVehicles() {
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles available.");
            return;
        }
        
        System.out.printf("%-15s %-15s %-15s %-10s %-10s %-10s%n", 
            "Vehicle Num", "Vehicle Name", "Vehicle Type", "Seats", "Price", "EV/Non-EV");
        for (Vehicle vehicle : vehicles) {
            vehicle.displayDetails();
        }
    }
}

class CVCorpRentalSystem {
    public static void main(String[] args) {
        RentalSystem rentalSystem = new RentalSystem();
        rentalSystem.vehicles.add(new Vehicle("C001", "Sedan", "Car", 4, 1000.0, true));
        rentalSystem.vehicles.add(new Vehicle("B001", "Cruiser", "Bike", 2, 300.0, false));
        rentalSystem.vehicles.add(new Vehicle("C002", "SUV", "Car", 6, 900.0, false));
        rentalSystem.vehicles.add(new Vehicle("B002", "Sports Bike", "Bike", 2, 350.0, true));

        rentalSystem.welcomeMessage();
        rentalSystem.mainMenu();
    }
}