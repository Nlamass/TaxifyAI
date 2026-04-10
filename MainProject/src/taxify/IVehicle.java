package taxify;

public interface IVehicle extends IMovable {

        public int getId();
        public ILocation getLocation();
        public ILocation getDestination();
        public IService getService();
        public IStatistics getStatistics();
        public IDriver getDriver();
        public void setCompany(ITaxiCompany company);
        public void pickService(IService service);
        public void pickSharedService(IUser secondUser, ILocation secondDropoff);
        public void startService();
        public void endService();
        public void notifyArrivalAtPickupLocation();
        public void notifyArrivalAtDropoffLocation();
        public boolean isFree();
        public boolean isInService(); //true when PICKUP or SERVICE (not free)
        public boolean canOfferPinkRide(); //true only if driver is female
        public double calculateCost();
        public String toString();

}
