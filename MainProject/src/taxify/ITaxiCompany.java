package taxify;

public interface ITaxiCompany {

	public String getName();
    	public int getTotalServices();
    	public boolean provideService(int user, RideType rideType);
    	public void arrivedAtPickupLocation(IVehicle vehicle);
    	public void arrivedAtDropoffLocation(IVehicle vehicle);
	public void arrivedAtSecondDropoffLocation(IVehicle vehicle);  //enhanced shared ride

}
