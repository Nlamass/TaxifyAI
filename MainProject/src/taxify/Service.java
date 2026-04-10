package taxify;

public class Service implements IService {
        private IUser user;
        private ILocation pickup;
        private ILocation dropoff;
        private int stars;

        //new fields
        private RideType rideType;
        private ServiceMode serviceMode;

        //shared ride fields
        private IUser secondUser;
        private ILocation secondDropoff;
        private int secondStars;
        private boolean secondPassengerDroppedOff;

        public Service(IUser user, ILocation pickup, ILocation dropoff, RideType rideType) {
                this.user = user;
                this.pickup = pickup;
                this.dropoff = dropoff;
                this.stars = 0;
                this.rideType = rideType;
                this.serviceMode = ServiceMode.SOLO;
                this.secondUser = null;
                this.secondDropoff = null;
                this.secondStars = 0;
                this.secondPassengerDroppedOff = false;
        }

        @Override
        public IUser getUser(){ 
                return this.user;
        }
        @Override
        public ILocation getPickupLocation(){
                return this.pickup;
        }
        @Override
        public ILocation getDropoffLocation(){
                return this.dropoff;
        }
        @Override
        public int getStars(){
                return this.stars;
        }
        @Override
        public void setStars(int stars){
                this.stars = stars;
        }
        @Override
        public RideType getRideType(){
                return this.rideType;
        }
        @Override
        public ServiceMode getServiceMode(){
                return this.serviceMode;
        }

        @Override
        public IUser getSecondUser(){ 
                return this.secondUser;
        }
        @Override
        public void setSecondUser(IUser u){
                this.secondUser = u; 
                this.serviceMode = ServiceMode.SHARED; 
        }
        @Override
        public ILocation getSecondDropoffLocation(){
                return this.secondDropoff;
        }
        @Override
        public void setSecondDropoffLocation(ILocation loc){ 
                this.secondDropoff = loc;
        }
        @Override
        public int getSecondStars(){
                return this.secondStars;
        }
        @Override
        public void setSecondStars(int s){
                this.secondStars = s;
        }
        @Override
        public boolean isSecondPassengerDroppedOff(){
                return this.secondPassengerDroppedOff;
        }
        @Override
        public void setSecondPassengerDroppedOff(boolean b){
                this.secondPassengerDroppedOff = b; 
        }

        @Override
        public int calculateDistance() {
                return Math.abs(this.pickup.getX() - this.dropoff.getX()) +
                    Math.abs(this.pickup.getY() - this.dropoff.getY());
        }

        @Override
        public String toString() {
                String base = this.getPickupLocation().toString() + " to " + this.getDropoffLocation().toString() +
                            " [" + this.rideType + "]";
                if (this.serviceMode == ServiceMode.SHARED && this.secondUser != null) {
                        base += " (shared with user " + this.secondUser.getId() + ")";
                }
                return base;
        }
}
