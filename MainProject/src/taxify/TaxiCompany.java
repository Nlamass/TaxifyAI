package taxify;

import java.util.List;

//taxiCompany manages users, vehicles, and services. it also acts as a Subject in the Observer pattern
public class TaxiCompany implements ITaxiCompany, ISubject {
    	private String name;
    	private List<IUser> users;
    	private List<IVehicle> vehicles;
    	private int totalServices;     //tracks number of active services
    	private IObserver observer;    //observer for notifications

    	public TaxiCompany(String name, List<IUser> users, List<IVehicle> vehicles) {
        	this.name = name;
        	this.users = users;
        	this.vehicles = vehicles;
        	this.totalServices = 0;

        	//link all users and vehicles to this company
        	for (IUser user : this.users)       
            		user.setCompany(this);

        	for (IVehicle vehicle : this.vehicles) 
            		vehicle.setCompany(this);
    	}

    	@Override public String getName(){
		return this.name;
	}

	@Override public int getTotalServices(){
		return this.totalServices;
	}

	@Override
    	public boolean provideService(int userId, RideType rideType) {
        	//find user requesting service
        	int userIndex = findUserIndex(userId);
        	//some extra checking that im adding
		if (userIndex == -1)
			return false;

        	IUser user = this.users.get(userIndex);

        	//find an available vehicle that satisfies ride conditions
        	int vehicleIndex = findSuitableVehicle(rideType);
        	if (vehicleIndex == -1)
			return false;

        	IVehicle vehicle = this.vehicles.get(vehicleIndex);

        	//generate random origin and destination, ensure vehicle is not too close to pickup
        	ILocation origin, destination;
        	do {
            		origin = ApplicationLibrary.randomLocation();
            		destination = ApplicationLibrary.randomLocation(origin);
        	} while (ApplicationLibrary.distance(origin, vehicle.getLocation()) < ApplicationLibrary.MINIMUM_DISTANCE);

        	//mark user as currently in a service
        	user.setService(true);

        	//create new service request
        	IService service = new Service(user, origin, destination, rideType);

        	//assign service to vehicle
        	vehicle.pickService(service);

        	//notify observer
        	notifyObserver("User " + user.getId() + " requests a " + rideType +  " service from " + service.toString() + ", assigned to " +
                       		vehicle.getClass().getSimpleName() + " " + vehicle.getId() + " at " + vehicle.getLocation());

        	this.totalServices++; //increment active services
        	return true;
    	}

    	@Override
    	public void arrivedAtPickupLocation(IVehicle vehicle) {
        	//notify that vehicle picked up the user
        	notifyObserver(String.format("%-8s", vehicle.getClass().getSimpleName()) + vehicle.getId() + " picks up user " + vehicle.getService().getUser().getId() +
               			" at " + vehicle.getLocation() + " [" + vehicle.getService().getRideType() + "]");

        	//only taxis with STANDARD rides can offer shared rides
        	if (vehicle instanceof Taxi && vehicle.getService().getRideType() == RideType.STANDARD) {
            		tryOfferSharedRide(vehicle);
        	}
    	}

    	@Override
    	public void arrivedAtDropoffLocation(IVehicle vehicle) {
        	IService service = vehicle.getService();
        	int userId = service.getUser().getId();
        	int userIndex = findUserIndex(userId);

        	//first passenger rates the service
        	this.users.get(userIndex).rateService(service);
        	this.users.get(userIndex).setService(false);

        	//if shared ride AND second passenger not dropped yet → continue trip
        	if (service.getServiceMode() == ServiceMode.SHARED && service.getSecondDropoffLocation() != null && !service.isSecondPassengerDroppedOff()) {

            		notifyObserver(String.format("%-8s", vehicle.getClass().getSimpleName()) + vehicle.getId() + " drops off user " + userId + 
                           				" (shared ride, continuing to second dropoff)");

            		//do NOT end service yet → second passenger still inside
            		return;
        	}

        	//If shared ride, handle second passenger rating
        	if (service.getServiceMode() == ServiceMode.SHARED && service.getSecondUser() != null) {

    			int secondUserId = service.getSecondUser().getId();
            		int secondIdx = findUserIndex(secondUserId);

            		if (secondIdx != -1) {
                		this.users.get(secondIdx).rateService(service, true);
                		this.users.get(secondIdx).setService(false);
            		}
        	}

        	//service fully completed
        	this.totalServices--;

        	notifyObserver(String.format("%-8s", vehicle.getClass().getSimpleName()) + vehicle.getId() + " drops off user " + userId +
                       				(service.getServiceMode() == ServiceMode.SHARED ? " (shared)" : ""));
    	}

    	@Override
    	public void arrivedAtSecondDropoffLocation(IVehicle vehicle) {
        	IService service = vehicle.getService();
        	IUser secondUser = service.getSecondUser();

        	//handle second passenger drop-off
        	if (secondUser != null) {
            		int idx = findUserIndex(secondUser.getId());

            		if (idx != -1) {
                		this.users.get(idx).rateService(service, true);
                		this.users.get(idx).setService(false);
            		}

            		//mark second passenger as dropped
            		service.setSecondPassengerDroppedOff(true);

            		notifyObserver(String.format("%-8s", vehicle.getClass().getSimpleName()) + vehicle.getId() + " drops off second user " 
							+ secondUser.getId() + " at " + vehicle.getLocation() +
                           				", continuing to drop off user " + service.getUser().getId());

            		//vehicle will now continue to first passenger dropoff
        	}
    	}

    	@Override
    	public void addObserver(IObserver observer) {
        	this.observer = observer;
    	}

    	@Override
   	 public void notifyObserver(String message) {
        	//send updates to observer
        	this.observer.updateObserver(message);
    	}

    	// =============== Shared ride logic ==============

    	private void tryOfferSharedRide(IVehicle vehicle) {
        	IService service = vehicle.getService();

        	for (IUser candidate : this.users) {

            		//candidate must be free and not the same user
            		if (candidate.getService() || candidate.getId() == service.getUser().getId())
				continue;

    			//simulate candidate being near vehicle
            		ILocation candidateLocation = ApplicationLibrary.randomLocation(vehicle.getLocation());

            		if (ApplicationLibrary.distance(vehicle.getLocation(), candidateLocation) > ApplicationLibrary.MINIMUM_DISTANCE)
				continue;

            		//random acceptance (~50% chance each)
           		boolean currentAccepts   = ApplicationLibrary.rand() % 2 == 0;
            		boolean candidateAccepts = ApplicationLibrary.rand() % 2 == 0;

            		if (currentAccepts && candidateAccepts) {

                		//generate second dropoff location
                		ILocation secondDropoff = ApplicationLibrary.randomLocation(vehicle.getLocation());

                		//add second passenger to the ride
                		vehicle.pickSharedService(candidate, secondDropoff);

                		notifyObserver("Shared ride offered and accepted: user " + service.getUser().getId() + " and user " +  candidate.getId() + " sharing " + vehicle.getClass().getSimpleName() + 
                               			" " + vehicle.getId() + " — second dropoff at " + secondDropoff);

                		return; //only one extra passenger allowed
            		}
        	}
    	}

    	// ================== Helpers ==================

    	//finds first available vehicle that matches ride type conditions
    	private int findSuitableVehicle(RideType rideType) {
        	int bestIndex = -1;

        	for (int i = 0; i < this.vehicles.size(); i++) {
            		IVehicle v = this.vehicles.get(i);

            		if (!v.isFree())
				continue;

            		//pink rides require special vehicles
            		if (rideType == RideType.PINK && !v.canOfferPinkRide())
				continue;

            		bestIndex = i;
           		break; //take first suitable vehicle
        	}
        	return bestIndex;
    	}

    	//finds user index by ID
    	private int findUserIndex(int id) {
        	for (int i = 0; i < this.users.size(); i++) {
            		if (this.users.get(i).getId() == id)
				return i;
        	}
        	return -1;
    	}
}
