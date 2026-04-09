package taxify;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TestProgram {

    public static void main(String[] args) {

        List<IUser> users = new ArrayList<IUser>();

        users.add(new User(1,"Asma","Yaiche",'F', LocalDate.of(1990, 3, 12)));
        users.add(new User(2,"Nicolas","Lamas", 'M', LocalDate.of(1985, 7, 24)));
        users.add(new User(3,"Stella","Williams",'F', LocalDate.of(1992, 11, 5)));
        users.add(new User(4,"Pepe","Brown",'M', LocalDate.of(1988, 1, 30)));
        users.add(new User(5,"Eva","James",'F', LocalDate.of(1995, 6, 18)));
        users.add(new User(6,"Edward","Y",'M', LocalDate.of(1980, 9, 22)));
        users.add(new User(7,"Grace", "Garcia",'F', LocalDate.of(1997, 4, 8)));
        users.add(new User(8,"David", "Lopez",  'M', LocalDate.of(1983, 12, 15)));
        users.add(new User(9,"Manuela","Escobar",'F', LocalDate.of(1991, 2, 27)));
        users.add(new User(10,"Inigo","Palacio",'M', LocalDate.of(1986, 8, 3)));
        users.add(new User(11,"Adriana","Anderson",'F', LocalDate.of(1993, 5, 19)));
        users.add(new User(12,"Guillermo", "Thomas",  'M', LocalDate.of(1998, 10, 11)));
        users.add(new User(13, "Ruth","Garcia",'F', LocalDate.of(1987, 3, 7)));
        users.add(new User(14,"Cesar","Maillo",'M', LocalDate.of(1994, 7, 29)));
        users.add(new User(15,"Cristina","Jackson", 'F', LocalDate.of(1996, 1, 14)));

        List<IVehicle> vehicles = new ArrayList<IVehicle>();

        vehicles.add(new Taxi   (1,  ApplicationLibrary.randomLocation()));
        vehicles.add(new Shuttle(2,  ApplicationLibrary.randomLocation()));
        vehicles.add(new Taxi   (3,  ApplicationLibrary.randomLocation()));
        vehicles.add(new Taxi   (4,  ApplicationLibrary.randomLocation()));
        vehicles.add(new Taxi   (5,  ApplicationLibrary.randomLocation()));
        vehicles.add(new Shuttle(6,  ApplicationLibrary.randomLocation()));
        vehicles.add(new Shuttle(7,  ApplicationLibrary.randomLocation()));
        vehicles.add(new Taxi   (8,  ApplicationLibrary.randomLocation()));
        vehicles.add(new Taxi   (9,  ApplicationLibrary.randomLocation()));
        vehicles.add(new Taxi   (10, ApplicationLibrary.randomLocation()));

	ITaxiCompany taxify = new TaxiCompany("Taxify", users, vehicles);
        ApplicationSimulator application = new ApplicationSimulator(taxify, users, vehicles);
        ((ISubject) taxify).addObserver(application);
 

        System.out.println("\n Initial service requests ");
        for (int i = 0; i < 10; i++) {
            application.requestService();
        }
 
        int iteration = 0;
 
        while (application.getTotalServices() > 0) {
 
            application.show();
 
            if (iteration < 5 && ApplicationLibrary.rand() % 3 == 0) {
                application.requestService();
            }
 
            application.update();
            iteration++;
        }
 
        application.showStatistics();
    }
}
