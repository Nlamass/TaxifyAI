package taxify;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TestProgram {
        public static void main(String[] args) {

                List<IUser> users = new ArrayList<IUser>();
                users.add(new User(1, "Asma", "Yaiche", 'F', LocalDate.of(1990, 3, 12)));
                users.add(new User(2, "Nicolas", "Lamas", 'M', LocalDate.of(1985, 7, 24)));
                users.add(new User(3, "Stella", "Williams", 'F', LocalDate.of(1992, 11, 5)));
                users.add(new User(4, "Pepe", "Brown", 'M', LocalDate.of(1988, 1, 30)));
                users.add(new User(5, "Eva", "James", 'F', LocalDate.of(1995, 6, 18)));
                users.add(new User(6, "Edward", "Y", 'M', LocalDate.of(1980, 9, 22)));
                users.add(new User(7, "Grace", "Garcia", 'F', LocalDate.of(1997, 4, 8)));
                users.add(new User(8, "David", "Lopez", 'M', LocalDate.of(1983, 12, 15)));
                users.add(new User(9, "Manuela", "Escobar", 'F', LocalDate.of(1991, 2, 27)));
                users.add(new User(10, "Inigo",  "Palacio", 'M', LocalDate.of(1986, 8, 3)));
                users.add(new User(11, "Adriana", "Anderson", 'F', LocalDate.of(1993, 5, 19)));
                users.add(new User(12, "Guillermo", "Thomas", 'M', LocalDate.of(1998, 10, 11)));
                users.add(new User(13, "Ruth", "Garcia", 'F', LocalDate.of(1987, 3, 7)));
                users.add(new User(14, "Cesar", "Maillo", 'M', LocalDate.of(1994, 7, 29)));
                users.add(new User(15, "Cristina", "Jackson", 'F', LocalDate.of(1996, 1, 14)));

                List<IDriver> drivers = new ArrayList<IDriver>();
                drivers.add(new Driver(1, "Sophie", "Diaz", 'F', LocalDate.of(1988, 4, 15), 8));
                drivers.add(new Driver(2, "Carlos", "Ruiz", 'M', LocalDate.of(1979, 6, 30), 15));
                drivers.add(new Driver(3, "Amara", "Amour", 'F', LocalDate.of(1993, 2, 10), 4));
                drivers.add(new Driver(4, "James", "Wilson", 'M', LocalDate.of(1985, 11, 5), 10));
                drivers.add(new Driver(5, "Yuki",  "Duki", 'F', LocalDate.of(1990, 8, 22), 6));
                drivers.add(new Driver(6, "Marcus", "Bee", 'M', LocalDate.of(1982, 3, 18), 12));
                drivers.add(new Driver(7, "Fatima", "Gueddah", 'F', LocalDate.of(1995, 7, 9), 3));
                drivers.add(new Driver(8, "Dmitri", "Volk", 'M', LocalDate.of(1977, 1, 25), 18));
                drivers.add(new Driver(9, "Priya", "XXX", 'F', LocalDate.of(1991, 5, 14), 7));
                drivers.add(new Driver(10,"Liam", "Waw", 'M', LocalDate.of(1986, 9, 3), 9));

                List<IVehicle> vehicles = new ArrayList<IVehicle>();
                vehicles.add(new Taxi (1,drivers.get(0), ApplicationLibrary.randomLocation())); // female
                vehicles.add(new Shuttle(2, drivers.get(1), ApplicationLibrary.randomLocation()));
                vehicles.add(new Taxi (3, drivers.get(2), ApplicationLibrary.randomLocation())); // female
                vehicles.add(new Taxi (4, drivers.get(3), ApplicationLibrary.randomLocation()));
                vehicles.add(new Taxi (5, drivers.get(4), ApplicationLibrary.randomLocation())); // female
                vehicles.add(new Shuttle(6, drivers.get(5), ApplicationLibrary.randomLocation()));
                vehicles.add(new Shuttle(7, drivers.get(6), ApplicationLibrary.randomLocation()));
                vehicles.add(new Taxi (8, drivers.get(7), ApplicationLibrary.randomLocation()));
                vehicles.add(new Shuttle (9, drivers.get(8), ApplicationLibrary.randomLocation())); // female
                vehicles.add(new Taxi (10, drivers.get(9), ApplicationLibrary.randomLocation()));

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
