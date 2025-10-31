import java.io.FileInputStream;
import java.util.Properties;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

class App extends JFrame {
	Container c;
	JLabel labHeading, labMsg;
	JButton btnCodingQuote, btnHappyQuote, btnConfidenceQuote, btnWorkQuote;

	App() {
		c = getContentPane();
		c.setLayout(null);	// Using null layout for absolute positioning
		c.setBackground(new Color(0, 49, 83)); // Dark blue background

		// Initialize components
		labHeading = new JLabel("Select a Category to get a Quote", JLabel.CENTER);
		btnCodingQuote = new JButton("Coding Quotes");
		btnHappyQuote = new JButton("Happy Quotes");
		btnConfidenceQuote = new JButton("Confidence Quotes");
		btnWorkQuote = new JButton("Work Quotes");
		labMsg = new JLabel("", JLabel.CENTER);

		// Set Fonts
		Font fButton = new Font("Arial", Font.BOLD, 20); // Font for buttons
		btnCodingQuote.setFont(fButton);
		btnHappyQuote.setFont(fButton);
		btnConfidenceQuote.setFont(fButton);
		btnWorkQuote.setFont(fButton);

		labMsg.setFont(new Font("Arial", Font.PLAIN, 22)); // Font for quote message
		labMsg.setForeground(Color.WHITE); // Text color for quote message

        // Set font and color for the heading label
        labHeading.setFont(new Font("Arial", Font.BOLD, 24)); // Larger, bold font for heading
        labHeading.setForeground(Color.WHITE); // Text color for heading

		// Add components to the container
		c.add(labHeading);
		c.add(btnCodingQuote);
		c.add(btnHappyQuote);
		c.add(btnConfidenceQuote);
		c.add(btnWorkQuote);
		c.add(labMsg);

		// --- SET BOUNDS PROPERLY ---
		// Heading: At the top, centered horizontally
		labHeading.setBounds(0, 10, 650, 30); // x=0, y=10, width=frame_width, height=30. Centering text within label's bounds.

		// First row of buttons (Coding, Happy)
		btnCodingQuote.setBounds(80, 60, 220, 40); // x=80, y=60
		btnHappyQuote.setBounds(380, 60, 220, 40); // x=380, y=60 (with 300px gap from Coding, or 80px from 300+220=600)

		// Second row of buttons (Confidence, Work) - give space after first row
		// Y-position: previous button's y + height + desired_gap (e.g., 60 + 40 + 10 = 110)
		btnConfidenceQuote.setBounds(80, 110, 220, 40);
		btnWorkQuote.setBounds(380, 110, 220, 40);

		// Message Label - give space after second row of buttons
		// Y-position: previous row's y + height + desired_gap (e.g., 110 + 40 + 10 = 160)
		labMsg.setBounds(80, 160, 500, 70); // Adjusted height to 70 for potential multi-line quotes
		// --- END SET BOUNDS PROPERLY ---


		// Set action commands
		btnCodingQuote.setActionCommand("coding");
		btnHappyQuote.setActionCommand("happy");
		btnConfidenceQuote.setActionCommand("confidence");
		btnWorkQuote.setActionCommand("work");

		// Create one ActionListener
		ActionListener listener = new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				String category = ae.getActionCommand();
				String quote = getQuoteFromDB(category);
				labMsg.setText("<html><center>" + quote + "</center></html>");
			}
		};

		// Attach to all buttons
		btnCodingQuote.addActionListener(listener);
		btnHappyQuote.addActionListener(listener);
		btnConfidenceQuote.addActionListener(listener);
		btnWorkQuote.addActionListener(listener);

		// Set frame properties
		setSize(650, 300); // Increased height to accommodate all elements cleanly
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setTitle("Quote Generator");
		setVisible(true);
		setLocationRelativeTo(null);
        setResizable(false); // Assuming you still want this
	}

	String getQuoteFromDB(String category) {
		String quote = "No quote found.";

		// 1. Declare variables to hold the config values
		Properties props = new Properties();
		String dbUrl = "";
		String dbUser = "";
		String dbPass = "";

		// 2. Read the configuration from the db.properties file
		try (FileInputStream fis = new FileInputStream("db.properties")) {
			// Load the data from the file into the Properties object
			props.load(fis);

			// Get the values using the keys defined in db.properties
			dbUrl = props.getProperty("db.url");
			dbUser = props.getProperty("db.username");
			dbPass = props.getProperty("db.password");

		} catch (Exception e) {
			// Handle error if the file is missing or cannot be read
			e.printStackTrace();
			return "Error: Database configuration file 'db.properties' not found or invalid.";
		}

		// 3. Establish the database connection using the loaded variables
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");

			// The secure way: variables are used instead of hardcoded strings
			Connection con = DriverManager.getConnection(
				dbUrl, dbUser, dbPass 
			);

			PreparedStatement pst = con.prepareStatement(
				"SELECT quote FROM quotes WHERE category = ? ORDER BY RAND() LIMIT 1"
			);
			pst.setString(1, category);
			ResultSet rs = pst.executeQuery();
			if (rs.next()) {
				quote = rs.getString("quote");
			}
			
			// Close resources
			rs.close();
			pst.close();
			con.close();
			
		} catch (Exception e) {
			e.printStackTrace();
			quote = "Error fetching quote. Check database connection or drivers.";
		}
		return quote;
	}
}

class QuoteGen {
	public static void main(String args[]) {
		 new App(); 
	}
}