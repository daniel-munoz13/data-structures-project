import java.util.Scanner;

public class main {
    static MedicalOffice MO = new MedicalOffice();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] arg){
        boolean nextScreen = false;
        String start = """
        Welcome to the medical office system.
        Please type the following if you are this role:
        D = Doctor
        N = Nurse
        S = Secretary
        P = Patient     
        Enter here:""";
        System.out.println(start);
        while(!nextScreen){
        String result = sc.next();
        if (result.equals("D")){

        }else if(result.equals("N")){

        }else if (result.equals("S")){

        }else if (result.equals("P")){

        }else{
            System.out.println("""
        Please enter again your choice: 
        D = Doctor
        N = Nurse
        S = Secretary
        P = Patient """);
        }
        }
        
    }
    
}
