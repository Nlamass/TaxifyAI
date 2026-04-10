package taxify;

public interface IService {

        public IUser getUser();
        public ILocation getPickupLocation();
        public ILocation getDropoffLocation();
        public int getStars();
        public void setStars(int stars);
        public int calculateDistance();

        //new features
        public RideType getRideType();
        public ServiceMode getServiceMode();

        //shared ride, second passenger
        public IUser getSecondUser();
        public void setSecondUser(IUser user);
        public ILocation getSecondDropoffLocation();
        public void setSecondDropoffLocation(ILocation location);
        public int getSecondStars();
        public void setSecondStars(int stars);
        public boolean isSecondPassengerDroppedOff();
        public void setSecondPassengerDroppedOff(boolean dropped);

        public String toString();
}
