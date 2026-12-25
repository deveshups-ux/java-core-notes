/*
 PEHCHANNE KA SHORTCUT (upar se neeche poochho):
   1. "class" likha hai?                        -> CLASS  (aage "abstract" ho to ABSTRACT CLASS)
   2. "interface" likha hai?                    -> INTERFACE
   3. ( ) hai, naam = class ka naam,
      aur return type NAHI?                     -> CONSTRUCTOR
   4. ( ) hai aur naam se pehle return type?    -> METHOD  (void, int, String...)
   5. ( ) nahi, bas "type naam;" ?              -> VARIABLE
*/

// ========== INTERFACE: sirf "kya karna hai" ki list ==========
interface Chargeable {
    void charge();                       // METHOD bina body ke (; par khatam)
}

// ========== ABSTRACT CLASS: adhoori class, iska object nahi banta ==========
abstract class Vehicle {
    String name;                         // VARIABLE (instance)

    Vehicle(String name) {               // CONSTRUCTOR: naam = Vehicle, return type nahi
        this.name = name;
        System.out.println("1. Vehicle ka constructor chala");
    }

    abstract void start();               // ABSTRACT METHOD: body nahi

    void stop() {                        // NORMAL METHOD: "void" return type hai
        System.out.println(name + " ruk gayi");
    }
}

// ========== NORMAL CLASS ==========
// extends = class se lena, implements = interface ka vaada poora karna
class Car extends Vehicle implements Chargeable {
    private int speed;                   // VARIABLE
    static int totalCars = 0;            // STATIC VARIABLE: sab objects ka ek hi

    static {                             // STATIC BLOCK: na naam, na ( )
        System.out.println("0. Static block chala (sirf ek baar)");
    }

    Car() {                              // CONSTRUCTOR (bina parameter)
        this("Simple Car");              // isi class ka doosra constructor bulaya
    }

    Car(String name) {                   // CONSTRUCTOR (overloaded)
        super(name);                     // parent (Vehicle) ka constructor
        totalCars++;
        System.out.println("2. Car ka constructor chala");
    }

    @Override
    void start() {                       // OVERRIDING: parent wala method, yahan body di
        System.out.println(name + " start hui");
    }

    @Override
    public void charge() {               // interface ka method (public likhna zaroori)
        System.out.println(name + " charge ho rahi hai");
    }

    public void setSpeed(int speed) {    // SETTER: value rakhta hai (POJO standard)
        this.speed = speed;
    }

    public int getSpeed() {              // GETTER: value wapas deta hai (POJO standard)
        return speed;
    }

    void horn() {                        // OVERLOADING: same naam...
        System.out.println("Peep");
    }

    void horn(int times) {               // ...par parameter alag
        for (int i = 0; i < times; i++) {
            System.out.println("Peep " + (i + 1));
        }
    }

    static void showTotal() {            // STATIC METHOD: ClassNaam.method() se call
        System.out.println("Total cars: " + totalCars);
    }
}

// ========== MAIN CLASS: program yahan se shuru ==========
public class Main {
    public static void main(String[] args) {   // METHOD (static, void)
        Car c = new Car("Nexon");        // "new" = object bana, constructor chala
        c.start();                       // object.method()
        c.charge();
        c.setSpeed(60);
        System.out.println("Speed: " + c.getSpeed());
        c.horn();
        c.horn(2);
        c.stop();
        Car.showTotal();                 // static: class ke naam se
    }
}
