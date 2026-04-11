package taxify;

import java.time.LocalDate;

public class Driver implements IDriver {
    	private int id;
    	private String firstName;
    	private String lastName;
    	private char gender;
    	private LocalDate birthDate;
    	private int yearsOfExperience;
    	private int totalStars;
    	private int totalRatings;

    	public Driver(int id, String firstName, String lastName, char gender, LocalDate birthDate, int yearsOfExperience) {
        	this.id = id;
        	this.firstName = firstName;
        	this.lastName = lastName;
        	this.gender = gender;
        	this.birthDate = birthDate;
        	this.yearsOfExperience = yearsOfExperience;
        	this.totalStars = 0;
        	this.totalRatings = 0;
    	}

    	@Override
    	public int getId() {
        	return this.id;
    	}

    	@Override
    	public String getFirstName() {
        	return this.firstName;
    	}

    	@Override
    	public String getLastName() {
        	return this.lastName;
    	}

    	@Override
    	public char getGender() {
        	return this.gender;
    	}

	@Override
    	public LocalDate getBirthDate() {
        	return this.birthDate;
    	}

    	@Override
    	public int getYearsOfExperience() {
        	return this.yearsOfExperience;
    	}

    	@Override
    	public double getRating() {
        	if (this.totalRatings == 0)
			return 0.0;
        	double rating = (double) this.totalStars / (double) this.totalRatings;
        	return Math.round(rating * 100.0) / 100.0;
    	}

    	@Override
    	public void updateRating(int stars) {
        	this.totalStars += stars;
        	this.totalRatings++;
    	}

    	@Override
    	public String toString() {
        	return this.id + " " + String.format("%-20s", this.firstName + " " + this.lastName) + " " + this.gender + " " + this.birthDate +
            		" exp: " + this.yearsOfExperience + " yrs" + " rating: " + this.getRating();
    	}
}
