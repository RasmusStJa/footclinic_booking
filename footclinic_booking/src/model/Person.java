package model;

public abstract class Person {
	private int id;
	private String name;
	private String phonenr;
	private String email;
	
		public Person (int id, String name, String phonenr, String email) {
			this.id = id;
			this.name = name;
			this.phonenr = phonenr;
			this.email = email;
		}
		
		public Person (String name, String phonenr, String email) {
			this(0, name, phonenr, email);
		}
		
		public Person () {
		}

		public int getId() {
			return id;
		}

		public void setId(int id) {
			this.id = id;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getPhonenr() {
			return phonenr;
		}

		public void setPhonenr(String phonenr) {
			this.phonenr = phonenr;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}

}
