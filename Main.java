import java.util.*;

// ----------------- Asset -----------------
class Asset {
    private String assetId;
    private String assetName;
    private String assetExpiry;

    public Asset(String assetId, String assetName, String assetExpiry) {
        setAssetId(assetId);
        this.assetName = assetName;
        this.assetExpiry = assetExpiry;
    }

    public void setAssetId(String assetId) {
        if (assetId != null && assetId.matches("^(DSK|LTP|IPH)-\\d{6}[HLhl]$")) {
            this.assetId = assetId;
        } else {
            this.assetId = null;
        }
    }

    public String getAssetId() {
        return assetId;
    }

    public void setAssetName(String assetName) {
        this.assetName = assetName;
    }

    public String getAssetName() {
        return assetName;
    }

    public void setAssetExpiry(String assetExpiry) {
        this.assetExpiry = assetExpiry;
    }

    public String getAssetExpiry() {
        return assetExpiry;
    }
}

// ----------------- Resources -----------------
class Resources {
    public static int getMonth(String month) {
        Map<String, Integer> monthMap = new HashMap<>();
        monthMap.put("Jan", 1);
        monthMap.put("Feb", 2);
        monthMap.put("Mar", 3);
        monthMap.put("Apr", 4);
        monthMap.put("May", 5);
        monthMap.put("Jun", 6);
        monthMap.put("Jul", 7);
        monthMap.put("Aug", 8);
        monthMap.put("Sep", 9);
        monthMap.put("Oct", 10);
        monthMap.put("Nov", 11);
        monthMap.put("Dec", 12);

        return monthMap.getOrDefault(month, 0);
    }
}

// ----------------- Exceptions -----------------
class InvalidAssetsException extends Exception {
    public InvalidAssetsException(String message) {
        super(message);
    }
}

class InvalidExperienceException extends Exception {
    public InvalidExperienceException(String message) {
        super(message);
    }
}

// ----------------- Employee -----------------
abstract class Employee {
    protected String employeeId;
    protected String employeeName;
    protected double salary;

    private static int contractIdCounter;
    private static int permanentIdCounter;

    static {
        contractIdCounter = 10000;
        permanentIdCounter = 10000;
    }

    public Employee(String employeeName) {
        setEmployeeName(employeeName);
    }

    public abstract void calculateSalary(float factor);

    public void setEmployeeName(String employeeName) {
        if (employeeName != null && employeeName.matches("([A-Z][a-zA-Z]+)( [A-Z][a-zA-Z]+)+")) {
            this.employeeName = employeeName;
        } else {
            this.employeeName = null;
        }
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setSalary(double salary) {
        this.salary = salary > 0 ? salary : 0;
    }

    public double getSalary() {
        return salary;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public static int getContractIdCounter() {
        return contractIdCounter;
    }

    public static void setContractIdCounter(int value) {
        contractIdCounter = value;
    }

    public static int getPermenantIdCounter() {
        return permanentIdCounter;
    }

    public static void setPermenantIdCounter(int value) {
        permanentIdCounter = value;
    }

    protected static String generateContractId() {
        return "C" + (++contractIdCounter);
    }

    protected static String generatePermanentId() {
        return "E" + (++permanentIdCounter);
    }
}

// ----------------- ContractEmployee -----------------
class ContractEmployee extends Employee {
    private double wagePerHour;

    public ContractEmployee(String employeeName, double wagePerHour) {
        super(employeeName);
        this.employeeId = Employee.generateContractId();
        this.wagePerHour = wagePerHour;
    }

    @Override
    public void calculateSalary(float hoursWorked) {
        double calculatedSalary = wagePerHour * hoursWorked;
        if (hoursWorked < 190) {
            int shortage = 190 - (int) hoursWorked;
            calculatedSalary -= (wagePerHour / 2.0) * shortage;
        }
        setSalary(Math.round(calculatedSalary));
    }

    public double getWagePerHour() {
        return wagePerHour;
    }
}

// ----------------- PermanentEmployee -----------------
class PermanentEmployee extends Employee {
    private double basicPay;
    private String[] salaryComponents;
    private Asset[] assets;

    public PermanentEmployee(String employeeName, double basicPay, String[] salaryComponents, Asset[] assets) {
        super(employeeName);
        this.employeeId = Employee.generatePermanentId();
        this.basicPay = basicPay;
        this.salaryComponents = salaryComponents;
        this.assets = assets;
    }

    public double calculateBonus(float experience) throws InvalidExperienceException {
        if (experience < 2.5f) {
            throw new InvalidExperienceException("A minimum of 2.5 years is required for bonus!");
        }
        if (experience < 5) return basicPay * 0.05;
        else if (experience < 10) return basicPay * 0.07;
        else return basicPay * 0.10;
    }

    @Override
    public void calculateSalary(float experience) {
        double da = 0, hra = 0, bonus = 0;
        for (String comp : salaryComponents) {
            String[] parts = comp.split("-");
            if (parts[0].equals("DA")) {
                da = (basicPay * Integer.parseInt(parts[1])) / 100.0;
            } else if (parts[0].equals("HRA")) {
                hra = (basicPay * Integer.parseInt(parts[1])) / 100.0;
            }
        }
        try {
            bonus = calculateBonus(experience);
        } catch (InvalidExperienceException e) {
            bonus = 0;
        }
        setSalary(Math.round(basicPay + da + hra + bonus));
    }

    public Asset[] getAssetsByDate(String lastDate) throws InvalidAssetsException {
        String[] parts = lastDate.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Resources.getMonth(parts[1]);
        int day = Integer.parseInt(parts[2]);

        List<Asset> validAssets = new ArrayList<>();
        for (Asset asset : assets) {
            String[] expParts = asset.getAssetExpiry().split("-");
            int expYear = Integer.parseInt(expParts[0]);
            int expMonth = Resources.getMonth(expParts[1]);
            int expDay = Integer.parseInt(expParts[2]);

            if (expYear < year ||
               (expYear == year && expMonth < month) ||
               (expYear == year && expMonth == month && expDay <= day)) {
                validAssets.add(asset);
            }
        }

        if (validAssets.isEmpty()) {
            throw new InvalidAssetsException("No assets found for the given criteria!");
        }

        return validAssets.toArray(new Asset[assets.length]); // fixed length
    }

    public Asset[] getAssets() {
        return assets;
    }
}

// ----------------- Admin -----------------
class Admin {
    public static void generateSalarySlip(Employee[] employees, float[] salaryFactor) {
        for (int i = 0; i < employees.length; i++) {
            employees[i].calculateSalary(salaryFactor[i]);
        }
    }

    public static int generateAssetsReport(Employee[] employees, String lastDate) {
        int total = 0;
        for (Employee emp : employees) {
            if (emp instanceof PermanentEmployee) {
                try {
                    Asset[] arr = ((PermanentEmployee) emp).getAssetsByDate(lastDate);
                    for (Asset a : arr) if (a != null) total++;
                } catch (InvalidAssetsException e) {
                    return -1;
                }
            }
        }
        return total;
    }

    public static String[] generateAssetsReport(Employee[] employees, char assetCategory) {
        List<String> ids = new ArrayList<>();
        for (Employee emp : employees) {
            if (emp instanceof PermanentEmployee) {
                Asset[] arr = ((PermanentEmployee) emp).getAssets();
                for (Asset a : arr) {
                    if (a.getAssetId().toUpperCase().startsWith(Character.toString(assetCategory).toUpperCase())) {
                        ids.add(a.getAssetId());
                    }
                }
            }
        }
        String[] result = new String[employees.length * 3];
        for (int i = 0; i < result.length; i++) {
            result[i] = i < ids.size() ? ids.get(i) : null;
        }
        return result;
    }
}

// ----------------- Tester -----------------
public class Main {
    public static void main(String[] args) {
        try {
            Asset[] assets = {
                new Asset("DSK-123456H", "Dell Laptop", "2024-Dec-10"),
                new Asset("LTP-654321L", "HP Laptop", "2025-Jan-15")
            };
            String[] salaryComp = {"DA-50", "HRA-20"};

            Employee e1 = new ContractEmployee("John Doe", 500);
            Employee e2 = new PermanentEmployee("Alice Smith", 30000, salaryComp, assets);

            Employee[] employees = {e1, e2};
            float[] factors = {200, 5};

            Admin.generateSalarySlip(employees, factors);
            for (Employee e : employees) {
                System.out.println(e.getEmployeeId() + " | " + e.getEmployeeName() + " | Salary: " + e.getSalary());
            }

            System.out.println("Assets before 2025-Jan-20: " + Admin.generateAssetsReport(employees, "2025-Jan-20"));

            String[] report = Admin.generateAssetsReport(employees, 'D');
            System.out.println("Assets starting with 'D': " + Arrays.toString(report));

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
