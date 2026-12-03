
CREATE TABLE Zipcode (
zipcode varchar(10) NOT NULL,
city varchar(50) NOT NULL,
CONSTRAINT PK_Zipcode PRIMARY KEY (zipcode)
);

CREATE TABLE Person (
person_id int IDENTITY(1,1) NOT NULL,
first_name varchar(50) NOT NULL,
last_name varchar(50) NOT NULL,
phone varchar(20) NOT NULL,
email varchar(100) NULL,
CONSTRAINT PK_Person PRIMARY KEY (person_id)
);

CREATE TABLE Patient (
patient_id int NOT NULL, -- PK & FK
cpr char(10) NOT NULL,
address varchar(100) NOT NULL,
zipcode varchar(10) NOT NULL,
CONSTRAINT PK_Patient PRIMARY KEY (patient_id), 
CONSTRAINT FK_Patient_Person FOREIGN KEY (patient_id) REFERENCES Person(person_id) ON DELETE CASCADE,
CONSTRAINT FK_Patient_Zipcode FOREIGN KEY (zipcode) REFERENCES Zipcode(zipcode),
CONSTRAINT UQ_Patient_CPR UNIQUE (cpr)
);

CREATE TABLE Employee (
employee_id int NOT NULL, -- PK & FK
type varchar(50) NOT NULL, -- fx. 'Behandler', 'Receptionist'
CONSTRAINT PK_Employee PRIMARY KEY (employee_id),
CONSTRAINT FK_Employee_Person FOREIGN KEY (employee_id) REFERENCES Person(person_id) ON DELETE CASCADE
);

CREATE TABLE Treatment (
treatment_id int IDENTITY(1,1) NOT NULL,
name varchar(100) NOT NULL,
duration_min int NOT NULL,
price decimal(10,2) NOT NULL,
CONSTRAINT PK_Treatment PRIMARY KEY (treatment_id),
CONSTRAINT UQ_Treatment_Name UNIQUE (name)
);

CREATE TABLE Reservation (
reservation_id int IDENTITY(1,1) NOT NULL,
date DATE NOT NULL,
start_time TIME NOT NULL,
status varchar(20) NOT NULL DEFAULT 'Booket', -- 'Booket', 'Gennemført', 'Aflyst', 'Pending'
patient_id int NOT NULL,
employee_id int NOT NULL,
treatment_id int NOT NULL,
CONSTRAINT PK_Reservation PRIMARY KEY (reservation_id),
CONSTRAINT FK_Reservation_Patient FOREIGN KEY (patient_id) REFERENCES Patient(patient_id),
CONSTRAINT FK_Reservation_Employee FOREIGN KEY (employee_id) REFERENCES Employee(employee_id),
CONSTRAINT FK_Reservation_Treatment FOREIGN KEY (treatment_id) REFERENCES Treatment(treatment_id)
);

CREATE TABLE SMS_Message (
sms_id int IDENTITY(1,1) NOT NULL,
message_text nvarchar(MAX) NOT NULL,
sent_at datetime2 NULL,
status varchar(20) NOT NULL DEFAULT 'Afventer',
reservation_id int NOT NULL,
employee_id int NOT NULL,
CONSTRAINT PK_SMS_Message PRIMARY KEY (sms_id),
CONSTRAINT UQ_SMS_Message UNIQUE (reservation_id),
CONSTRAINT FK_SMS_Message_Reservation FOREIGN KEY (reservation_id) REFERENCES Reservation(reservation_id) ON DELETE CASCADE,
CONSTRAINT FK_SMS_Message_Employee FOREIGN KEY (employee_id) REFERENCES Employee(employee_id)
);

CREATE TABLE Waitlist (
waitlist_id int IDENTITY(1,1) NOT NULL,
date_added datetime2 NOT NULL DEFAULT GETDATE(),
patient_id int NOT NULL,
treatment_id int NOT NULL,
employee_id int NOT NULL,
CONSTRAINT PK_Waitlist PRIMARY KEY (waitlist_id),
CONSTRAINT FK_Waitlist_Patient FOREIGN KEY (patient_id) REFERENCES Patient(patient_id) ON DELETE CASCADE,
CONSTRAINT FK_Waitlist_Treatment FOREIGN KEY (treatment_id) REFERENCES Treatment(treatment_id),
CONSTRAINT FK_Waitlist_Employee FOREIGN KEY (employee_id) REFERENCES Employee(employee_id)
);

CREATE TABLE JournalEntry (
entry_id int IDENTITY(1,1) NOT NULL,
entry_date datetime2 NOT NULL DEFAULT GETDATE(),
notes nvarchar(MAX) NOT NULL,
reservation_id int NOT NULL,
CONSTRAINT PK_JournalEntry PRIMARY KEY (entry_id),
CONSTRAINT FK_JournalEntry_Reservation FOREIGN KEY (reservation_id) REFERENCES Reservation(reservation_id)
);

CREATE TABLE Product (
product_id int IDENTITY(1,1) NOT NULL,
name varchar(100) NOT NULL,
price decimal(10,2) NOT NULL,
purchase_price decimal(10,2) NOT NULL DEFAULT 0.00,
qty int NOT NULL DEFAULT 0,
CONSTRAINT PK_Product PRIMARY KEY (product_id)
);

CREATE TABLE Invoice (
invoice_id int IDENTITY(1,1) NOT NULL,
invoice_date DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
payment_status varchar(20) NOT NULL DEFAULT 'Udestående',
patient_id int NOT NULL,
CONSTRAINT PK_Invoice PRIMARY KEY (invoice_id),
CONSTRAINT FK_Invoice_Patient FOREIGN KEY (patient_id) REFERENCES Patient(patient_id)
);

CREATE TABLE InvoiceLine (
invoice_line_id int IDENTITY(1,1) NOT NULL,
qty int NOT NULL CHECK (qty > 0),
unit_price decimal(10,2) NOT NULL,
invoice_id int NOT NULL,
treatment_id int NULL,
product_id int NULL,
CONSTRAINT PK_InvoiceLine PRIMARY KEY (invoice_line_id),
CONSTRAINT FK_InvoiceLine_Invoice FOREIGN KEY (invoice_id) REFERENCES Invoice(invoice_id) ON DELETE CASCADE,
CONSTRAINT FK_InvoiceLine_Treatment FOREIGN KEY (treatment_id) REFERENCES Treatment(treatment_id),
CONSTRAINT FK_InvoiceLine_Product FOREIGN KEY (product_id) REFERENCES Product(product_id),
CONSTRAINT CK_InvoiceLine_ItemType CHECK (
		(product_id IS NOT NULL AND treatment_id IS NULL) OR
		(product_id IS NULL AND treatment_id IS NOT NULL)
	)
);






