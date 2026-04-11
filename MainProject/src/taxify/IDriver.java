package taxify;

import java.time.LocalDate;

public interface IDriver {

	public int getId();
    	public String getFirstName();
    	public String getLastName();
    	public char getGender();
    	public LocalDate getBirthDate();
    	public int getYearsOfExperience();
    	public double getRating();
    	public void updateRating(int stars);
    	public String toString();

}
