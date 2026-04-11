package taxify;

public abstract class Vehicle implements IVehicle {
        private int id;
        private IDriver driver;
        private ITaxiCompany company;
        private IService service;
        private VehicleStatus status;
        private ILocation location;
        private ILocation destination;
        private IStatistics statistics;
        private IRoute route;

        public Vehicle(int id, IDriver driver, ILocation location) {
                this.id = id;
                this.driver = driver;
                this.service = null;
                this.status = VehicleStatus.FREE;
                this.location = location;
                this.destination = ApplicationLibrary.randomLocation(this.location);
                this.statistics = new Statistics();
                this.route = new Route(this.location, this.destination);
        }

        @Override 
        public int getId(){ 
                return this.id;
        }
        @Override 
        public ILocation getLocation(){ 
                return this.location;
        }
        @Override public ILocation getDestination(){ 
                return this.destination; 
        }
        @Override public IService getService(){ 
                return this.service;
        }
        @Override public IStatistics getStatistics(){
                return this.statistics;
        }
        @Override public IDriver getDriver(){ 
                return this.driver;
        }

        @Override
        public boolean canOfferPinkRide() {
                return this.driver != null && this.driver.getGender() == 'F';
        }

        @Override
        public void setCompany(ITaxiCompany company) {
                this.company = company;
        }

        @Override
        public void pickService(IService service) {
                this.service = service;
                this.destination = service.getPickupLocation();
                this.route = new Route(this.location, this.destination);
                this.status = VehicleStatus.PICKUP;
        }

        @Override
        public void pickSharedService(IUser secondUser, ILocation secondDropoff) {
                //accept a second passenger mid-ride (vehicle is already in SERVICE status)
                this.service.setSecondUser(secondUser);
                this.service.setSecondDropoffLocation(secondDropoff);
                secondUser.setService(true);
        }

        @Override
        public void startService() {
                this.destination = this.service.getDropoffLocation();
                this.route = new Route(this.location, this.destination);
                this.status = VehicleStatus.SERVICE;
        }

        @Override
        public void endService() {
                //update driver rating if stars given
                if (this.service.getStars() != 0) {
                        this.driver.updateRating(this.service.getStars());
                }

                //shared ride, meaning apply discount (20%) to billing & handle second passenger stats
                double cost = this.calculateCost();
                if (this.service.getServiceMode() == ServiceMode.SHARED) {
                        cost = cost * 0.80; // 20% shared discount
                }

                this.statistics.updateBilling(cost);
                this.statistics.updateDistance(this.service.calculateDistance());
                this.statistics.updateServices();

                if (this.service.getStars() != 0) {
                        this.statistics.updateStars(this.service.getStars());
                        this.statistics.updateReviews();
                }

                //second passenger rating
                if (this.service.getServiceMode() == ServiceMode.SHARED &&
                        this.service.getSecondStars() != 0) {
                        this.statistics.updateStars(this.service.getSecondStars());
                        this.statistics.updateReviews();
                        this.driver.updateRating(this.service.getSecondStars());
                }

                this.service = null;
                this.destination = ApplicationLibrary.randomLocation(this.location);
                this.route = new Route(this.location, this.destination);
                this.status = VehicleStatus.FREE;
        }

        @Override
        public boolean isFree() {
                return this.status == VehicleStatus.FREE;
        }

        @Override
        public boolean isInService() {
                return this.status == VehicleStatus.SERVICE;
        }

        @Override
        public void notifyArrivalAtPickupLocation() {
                this.company.arrivedAtPickupLocation(this);
                this.startService();
        }

        @Override
        public void notifyArrivalAtDropoffLocation() {
                this.company.arrivedAtDropoffLocation(this);
                this.endService();
        }

        @Override
        public void move() {
            //empty route means rebuild and skip this tick
            if (!this.route.hasLocations()) {
                    this.destination = ApplicationLibrary.randomLocation(this.location);
                    this.route = new Route(this.location, this.destination);
                    return;
            }

            this.location = this.route.getNextLocation();

            if (!this.route.hasLocations()) {
                    if (this.service == null) {
                            this.destination = ApplicationLibrary.randomLocation(this.location);
                            this.route = new Route(this.location, this.destination);
                    } else {
                            ILocation origin      = this.service.getPickupLocation();
                            ILocation dropoff     = this.service.getDropoffLocation();
                            ILocation dropoff2    = this.service.getSecondDropoffLocation();

                            if (this.location.getX() == origin.getX() && this.location.getY() == origin.getY()) {
                                    notifyArrivalAtPickupLocation();

                            } else if (dropoff2 != null && !this.service.isSecondPassengerDroppedOff() &&
                                    this.location.getX() == dropoff2.getX() && this.location.getY() == dropoff2.getY()) {
                                    //enhanced shared: drop second passenger first (dropoff2 comes before dropoff1
                                    //only if the company arranged it that way; here we check both)
                                    this.company.arrivedAtSecondDropoffLocation(this);

                            } else if (this.location.getX() == dropoff.getX() && this.location.getY() == dropoff.getY()) {
                                    notifyArrivalAtDropoffLocation();
                            }
                    }
            }
        }

        @Override
        public double calculateCost() {
                return this.service.calculateDistance();
        }

        @Override
        public String toString() {
                String tag = "";
                if (this.service != null) {
                        tag = " [" + this.service.getRideType() + "]";
                        if (this.service.getServiceMode() == ServiceMode.SHARED)
                                tag += "[SHARED]";
                }
                return this.id + " at " + this.location + " driving to " + this.destination + tag +
                        ((this.status == VehicleStatus.FREE)    ? " is free with path " + this.route.toString() :
                        ((this.status == VehicleStatus.PICKUP)  ? " to pickup user " + this.service.getUser().getId() :
                                                            " in service "));
        }
}
