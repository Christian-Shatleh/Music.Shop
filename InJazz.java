import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import javafx.scene.shape.Circle;
import javafx.scene.text.TextAlignment;

public class InJazz extends Application {
    public static ArrayList<User> users = User.loadUsersFromFile("USERS.txt");

    private static boolean isLoggedIn = false;
    private static AudioClip currentlyPlayingSound = null;
    private static User currentUser = null;

    @Override
    public void start(Stage primaryStage) {
        try {
            primaryStage.setTitle("InJazz Online Market");
            primaryStage.setScene(buildRandomProductsPage(primaryStage));
            primaryStage.setMaximized(true);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to start the application: " + e.getMessage());
        }
    }

    private Scene buildRandomProductsPage(Stage stage) {
        try {
            // Create the buttons
            Button signInBtn = new Button();
            if (isLoggedIn) {
                signInBtn.setText("Logout 🎵");
            } else if (!isLoggedIn) {
                signInBtn.setText("Sign in 🎵");
            }
            signInBtn.setStyle(
                    "-fx-background-color: #E74C3C;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 35;" +
                            "-fx-font-family: 'Lucida Calligraphy';" +
                            "-fx-padding: 12 30;" +
                            "-fx-background-radius: 10;" +
                            "-fx-cursor: hand;");
            signInBtn.setOnAction(e -> stage.setScene(buildLoginScene(stage)));

            // Create Cart Button
            Button cartBtn = new Button("🛒 Cart");
            cartBtn.setStyle(
                    "-fx-background-color: #4CAF50;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 40;" +
                            "-fx-font-family: 'Lucida Calligraphy';" +
                            "-fx-padding: 12 30;" +
                            "-fx-background-radius: 10;" +
                            "-fx-cursor: hand;");
            cartBtn.setOnAction(e -> {
                if (!isLoggedIn) {
                    showAlert(Alert.AlertType.WARNING, "Error", "You Need to Sign in the Manage Your Cart");
                } else {
                    showCartScene(stage);
                }
            });

            ImageView logo = new ImageView(new Image("images/logo!.png"));
            logo.setFitWidth(390);
            logo.setFitHeight(390);
            logo.setPreserveRatio(true);

            // Spacer
            Region spacer = new Region();
            spacer.setPrefWidth(270);
            Region spacer2 = new Region();
            spacer2.setPrefWidth(300);
            HBox topBar = new HBox(signInBtn, spacer, logo, spacer2, cartBtn);
            topBar.setPadding(new Insets(10));
            topBar.setAlignment(Pos.CENTER);

            // Title
            Label title = new Label("Featured  Products");

            title.setPadding(new Insets(20, 0, 20, 0));
            title.setStyle("-fx-effect: dropshadow(gaussian, rgba(255, 255, 255, 0.5), 10, 0, 0, 2);" +
                    "-fx-text-fill: white;" +
                    "-fx-font-family: 'Lucida Calligraphy';" +
                    "-fx-font-size: 30;");
            HBox titleBox = new HBox(title);
            titleBox.setAlignment(Pos.CENTER);

            // Product hBox
            HBox productHBox = new HBox(20);
            productHBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1);" +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);");

            productHBox.setPadding(new Insets(20));
            productHBox.setAlignment(Pos.CENTER_LEFT);
            productHBox.setMinWidth(Region.USE_COMPUTED_SIZE);
            productHBox.setPrefWidth(Region.USE_COMPUTED_SIZE);
            productHBox.setMaxWidth(Double.MAX_VALUE);

            // Load and shuffle the products
            ArrayList<Product> products = Product.loadProductsFromFile("Products.txt");
            if (products != null && !products.isEmpty()) {
                Collections.shuffle(products);

                for (Product product : products) { // Load all the products
                    VBox productBox = new VBox(10);
                    productBox.setAlignment(Pos.CENTER);
                    productBox.setPadding(new Insets(10));
                    productHBox.setStyle(
                            "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                                    "-fx-background-radius: 15;" +
                                    "-fx-border-radius: 15;" +
                                    "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                                    "-fx-border-width: 2;" +
                                    "-fx-padding: 20;");

                    productBox.setPrefWidth(250);

                    try {
                        ImageView productImageView = new ImageView(new Image("images/" + product.getProductImage()));
                        productImageView.setFitWidth(200);
                        productImageView.setFitHeight(200);
                        productImageView.setPreserveRatio(false);
                        productImageView.setSmooth(true);
                        productImageView.setCache(true);

                        StackPane imageContainer = new StackPane(productImageView);
                        imageContainer.setPrefSize(200, 200);
                        imageContainer.setMaxSize(200, 200);

                        Label nameLabel = new Label(product.getProductName());
                        nameLabel.setFont(Font.font("Lucida Calligraphy", FontWeight.BOLD, 16));
                        nameLabel.setWrapText(true);

                        Label priceLabel = new Label(String.format("Price: $%.2f", product.getProductPrice()));
                        priceLabel.setFont(Font.font("Lucida Calligraphy", 14));

                        Label madeInLabel = new Label("Made in: " + product.getMadeIn());
                        madeInLabel.setFont(Font.font("Lucida Calligraphy", 14));

                        Button soundButton = new Button("Play Sound 🎵");
                        // Initial style
                        String normalStyle = "-fx-background-color: rgb(83, 156, 216);" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 14;" +
                                "-fx-padding: 10 20;" +
                                "-fx-background-radius: 8;" +
                                "-fx-cursor: hand;";

                        String pressedStyle = "-fx-background-color:rgb(33, 75, 109);" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 14;" +
                                "-fx-padding: 10 20;" +
                                "-fx-background-radius: 8;" +
                                "-fx-cursor: hand;";

                        soundButton.setStyle(normalStyle);
                        String soundFile = product.getProductName() + ".wav";

                        soundButton.setOnAction(e -> {
                            try {
                                // Stop currently playing sound if any
                                if (currentlyPlayingSound != null) {
                                    currentlyPlayingSound.stop();
                                }

                                AudioClip sound = new AudioClip(
                                        getClass().getResource("Audios/" + soundFile).toString());
                                sound.play();
                                currentlyPlayingSound = sound;

                                // Change to pressed style
                                soundButton.setStyle(pressedStyle);

                                // Revert to normal style after a period of time
                                PauseTransition pause = new PauseTransition(Duration.seconds(0.2));
                                pause.setOnFinished(event -> soundButton.setStyle(normalStyle));
                                pause.play();
                            } catch (Exception ex) {
                                showAlert(Alert.AlertType.ERROR, "Error", "Sound file not found for this product.");
                            }
                        });

                        productBox.getChildren().addAll(productImageView, nameLabel, priceLabel, madeInLabel,
                                soundButton);
                        productHBox.getChildren().add(productBox);

                    } catch (Exception e) {
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to load product: " + e.getMessage());
                    }
                }
            } else {
                Label noProductsLabel = new Label("No products available");
                noProductsLabel.setFont(Font.font("Arial", 18));
                productHBox.getChildren().add(noProductsLabel);
            }

            // ScrollPane
            ScrollPane scrollPane = new ScrollPane(productHBox);
            scrollPane.setFitToHeight(true);
            scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

            // Auto-scroll Timeline
            Timeline autoScroll = new Timeline(

                    new KeyFrame(Duration.millis(16), e -> {
                        double currentX = productHBox.getTranslateX();
                        double nextX = currentX - 0.75;
                        double maxScroll = -productHBox.getWidth() + scrollPane.getWidth();
                        if (nextX < maxScroll) {
                            nextX = 0;
                        }
                        productHBox.setTranslateX(nextX);
                    }));
            autoScroll.setCycleCount(Animation.INDEFINITE);
            autoScroll.play();
            scrollPane.setOnMouseEntered(e -> {
                Timeline autoScroll1 = new Timeline(

                        new KeyFrame(Duration.millis(16), E -> {
                            double currentX = productHBox.getTranslateX();
                            double nextX = currentX - 0.2;
                            double maxScroll = -productHBox.getWidth() + scrollPane.getWidth();
                            if (nextX < maxScroll) {
                                nextX = 0;
                            }
                            productHBox.setTranslateX(nextX);
                        }));
                autoScroll1.setCycleCount(Animation.INDEFINITE);
                autoScroll1.play();
                autoScroll.stop();
            });
            scrollPane.setOnMouseExited(e -> {
                autoScroll.play();

            });

            // Main Layout
            VBox mainLayout = new VBox(10, topBar, titleBox, scrollPane);
            mainLayout.setStyle(
                    "-fx-background-color: #2C3E50; -fx-background-opacity: 0.1;");

            Scene scene = new Scene(mainLayout, 1925, 1000);

            return scene;

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to build random products page: " + e.getMessage());
            return buildLoginScene(stage);
        }
    }

    private Scene buildLoginScene(Stage stage) {
        // Background container
        StackPane mainContainer = new StackPane();
        mainContainer.setStyle(
                "-fx-background-color: #2C3E50; ");

        // Login panel with glass effect
        VBox loginPanel = new VBox(25);
        loginPanel.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 40;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);");
        loginPanel.setMaxWidth(450);
        loginPanel.setAlignment(Pos.CENTER);

        // Logo
        ImageView logo = new ImageView(new Image("images/logo!.png"));
        logo.setFitWidth(250);
        logo.setFitHeight(250);

        // title
        Text title = new Text("Instruments Online Market");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setFill(Color.WHITE);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 2);");

        // Welcome message
        Label welcomeLabel = new Label("Welcome to the Music World! 🎼");
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16; -fx-font-style: italic;");

        // Username field
        HBox usernameBox = new HBox(15);
        TextField userField = new TextField();
        userField.setPromptText("Enter your username");
        userField.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.9);" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 12;" +
                        "-fx-font-size: 14;" +
                        "-fx-prompt-text-fill: #666;");
        userField.setPrefWidth(300);
        Label userIcon = new Label("👤");
        userIcon.setStyle("-fx-font-size: 25;");
        usernameBox.getChildren().addAll(userIcon, userField);
        usernameBox.setAlignment(Pos.CENTER_LEFT);

        // Password field and show pass
        HBox passwordBox = new HBox(15);
        PasswordField passField = new PasswordField();
        TextField passTextField = new TextField();
        passField.setPromptText("Enter your password");
        passTextField.setPromptText("Enter your password");

        for (TextField field : new TextField[] { passField, passTextField }) {
            field.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.9);" +
                            "-fx-background-radius: 10;" +
                            "-fx-padding: 12;" +
                            "-fx-font-size: 14;" +
                            "-fx-prompt-text-fill: #666;");
            field.setPrefWidth(300);
        }

        passTextField.setVisible(false);
        passTextField.setManaged(false);
        passField.textProperty().bindBidirectional(passTextField.textProperty());

        Label passIcon = new Label("🔒");
        passIcon.setStyle("-fx-font-size: 24;");
        Button showPass = new Button("🎵");
        showPass.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 18;");
        showPass.setOnAction(e -> {
            boolean isHidden = passField.isVisible();
            passField.setVisible(!isHidden);
            passField.setManaged(!isHidden);
            passTextField.setVisible(isHidden);
            passTextField.setManaged(isHidden);
            showPass.setText(isHidden ? "🎼" : "🎵");
        });

        passwordBox.getChildren().addAll(passIcon, passField, passTextField, showPass);
        passwordBox.setAlignment(Pos.CENTER_LEFT);

        // Login Button
        Button loginBtn = new Button("Play Music! 🎻");
        loginBtn.setStyle(
                "-fx-background-color: #E74C3C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16;" +
                        "-fx-padding: 15 40;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");

        loginBtn.setMaxWidth(Double.MAX_VALUE);

        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(
                "-fx-background-color: #C0392B;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16;" +
                        "-fx-padding: 15 40;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(
                "-fx-background-color: #E74C3C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16;" +
                        "-fx-padding: 15 40;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"));

        // SignUp Button
        Button signUpBtn = new Button("Join the Orchestra! 🎺");
        signUpBtn.setStyle(
                "-fx-background-color: #3498DB;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 12 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");

        signUpBtn.setMaxWidth(Double.MAX_VALUE);

        signUpBtn.setOnAction(e -> stage.setScene(buildSignUpScene(stage)));

        // Delete Account Button
        Button deleteBtn = new Button("Exit the Stage 🎭");
        deleteBtn.setStyle(
                "-fx-background-color: #95A5A6;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 12 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setOnAction(e -> stage.setScene(buildDeleteScene(stage)));

        // Add components to panel
        loginPanel.getChildren().addAll(
                logo,
                title,
                welcomeLabel,
                usernameBox,
                passwordBox,
                loginBtn,
                signUpBtn,
                deleteBtn);

        mainContainer.getChildren().add(loginPanel);

        // Key Events for Enter
        userField.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("ENTER")) {
                passField.requestFocus();
            }
        });

        passField.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("ENTER")) {
                loginBtn.fire();
            }
        });

        passTextField.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("ENTER")) {
                loginBtn.fire();
            }
        });

        // Login logic
        loginBtn.setOnAction(e -> {
            String username = userField.getText();
            String password = passField.isVisible() ? passField.getText() : passTextField.getText();
            Optional<User> foundUser = users.stream()
                    .filter(user -> user.getUsername().equals(username) && user.getPassword().equals(password))
                    .findFirst();

            if (foundUser.isPresent()) {
                Alert termsAlert = new Alert(Alert.AlertType.CONFIRMATION);
                termsAlert.setTitle("Terms and Conditions");
                termsAlert.setHeaderText("Please accept the Terms and Conditions to continue.");
                termsAlert.setContentText(
                        "By clicking 'Accept', you agree that you should give\n this presentation a great mark that makes the programers satisfied.");

                ButtonType acceptButton = new ButtonType("Accept", ButtonBar.ButtonData.OK_DONE);
                ButtonType declineButton = new ButtonType("Decline", ButtonBar.ButtonData.CANCEL_CLOSE);

                termsAlert.getButtonTypes().setAll(acceptButton, declineButton);

                Optional<ButtonType> result = termsAlert.showAndWait();
                if (result.isPresent() && result.get() == acceptButton) {
                    showCategoriesPane(stage);
                    isLoggedIn = true;
                    currentUser = foundUser.get();
                } else {
                    showAlert(Alert.AlertType.INFORMATION, "Terms Not Accepted",
                            "You must accept the terms to log in.");
                }

            } else {
                showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password.");
            }
        });

        Scene scene = new Scene(mainContainer, 1925, 1000);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.setTitle("Login");
        return scene;
    }

    private Scene buildSignUpScene(Stage stage) {
        // Main container
        StackPane mainContainer = new StackPane();
        mainContainer.setStyle(
                "-fx-background-color: #2C3E50; " +
                        "-fx-background-size: 200px;");

        // Signup panel
        VBox signUpPanel = new VBox(25);
        signUpPanel.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 40;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);");
        signUpPanel.setMaxWidth(450);
        signUpPanel.setAlignment(Pos.CENTER);

        // Logo
        ImageView logo = new ImageView(new Image("images/logo!.png"));
        logo.setFitWidth(250);
        logo.setFitHeight(250);
        logo.setPreserveRatio(true);

        // Title
        Text title = new Text("Instruments Online Market");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setFill(Color.WHITE);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 2);");

        // Welcome Label
        Label welcomeLabel = new Label("Welcome to the Music World! 🎼");
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16; -fx-font-style: italic;");
        welcomeLabel.setAlignment(Pos.CENTER);

        // Username input
        HBox usernameBox = new HBox(15);
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.9);" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 12;" +
                        "-fx-font-size: 14;" +
                        "-fx-prompt-text-fill: #666;");
        usernameField.setPrefWidth(300);

        Label userIcon = new Label("👤");
        userIcon.setStyle("-fx-font-size: 29;");
        usernameBox.getChildren().addAll(userIcon, usernameField);
        usernameBox.setAlignment(Pos.CENTER_LEFT);

        // Password input
        HBox passwordBox = new HBox(15);
        PasswordField passField = new PasswordField();
        TextField passTextField = new TextField();
        passField.setPromptText("Enter your password");
        passTextField.setPromptText("Enter your password");

        for (TextField field : new TextField[] { passField, passTextField }) {
            field.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.9);" +
                            "-fx-background-radius: 10;" +
                            "-fx-padding: 12;" +
                            "-fx-font-size: 14;" +
                            "-fx-prompt-text-fill: #666;");
            field.setPrefWidth(300);
        }

        passTextField.setVisible(false);
        passTextField.setManaged(false);
        passField.textProperty().bindBidirectional(passTextField.textProperty());

        Label passIcon = new Label("🔒");
        passIcon.setFont(Font.font("Segoe UI Emoji", 20));
        Button toggleEyeBtn = new Button("🎵");
        toggleEyeBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 18;");
        toggleEyeBtn.setOnAction(e -> {
            boolean isHidden = passField.isVisible();
            passField.setVisible(!isHidden);
            passField.setManaged(!isHidden);
            passTextField.setVisible(isHidden);
            passTextField.setManaged(isHidden);
            toggleEyeBtn.setText(isHidden ? "🎼" : "🎵");
        });

        passwordBox.getChildren().addAll(passIcon, passField, passTextField, toggleEyeBtn);
        passwordBox.setAlignment(Pos.CENTER_LEFT);
        // Create Account Button
        Button createAccountBtn = new Button("Join the Orchestra! 🎺");
        createAccountBtn.setStyle(
                "-fx-background-color: #3498DB;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 12 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");
        createAccountBtn.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(createAccountBtn, Priority.ALWAYS);
        usernameField.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("ENTER")) {
                passField.requestFocus();
            }
        });

        passField.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("ENTER")) {
                createAccountBtn.fire();
            }
        });

        passTextField.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("ENTER")) {
                createAccountBtn.fire();
            }
        });

        createAccountBtn.setOnAction(e -> {
            String newUsername = usernameField.getText();
            String newPassword = passField.isVisible() ? passField.getText() : passTextField.getText();

            Alert alert = new Alert(Alert.AlertType.NONE);
            alert.setHeaderText(null);

            if (newUsername.isEmpty() || newPassword.isEmpty()) {
                alert.setAlertType(Alert.AlertType.WARNING);
                alert.setContentText("You must enter both username and password.");
                alert.showAndWait();
            } else if (newUsername.contains(" ") || newPassword.contains(" ")) {
                alert.setAlertType(Alert.AlertType.WARNING);
                alert.setContentText("Username and password must not contain spaces.");
                alert.showAndWait();
            } else {
                boolean success = User.createNewUser(newUsername, newPassword);
                if (success) {
                    alert.setAlertType(Alert.AlertType.INFORMATION);
                    alert.setContentText("Account created successfully!");
                    alert.showAndWait();

                    // Reload the users list after creating new user
                    users = User.loadUsersFromFile("USERS.txt");

                    stage.setScene(buildLoginScene(stage));
                    stage.setTitle("Instruments Online Market - Login");
                } else {
                    alert.setAlertType(Alert.AlertType.ERROR);
                    alert.setContentText("Username already exists. Please choose another username.");
                    alert.showAndWait();
                }
            }
        });

        // Exit Button
        Button exitBtn = new Button("Return To Login 🎭");
        exitBtn.setStyle(
                "-fx-background-color: #95A5A6;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 12 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");
        exitBtn.setMaxWidth(Double.MAX_VALUE);
        exitBtn.setOnAction(e -> buildLoginScene(stage));

        // Add elements to panel
        signUpPanel.getChildren().addAll(
                logo,
                title,
                welcomeLabel,
                usernameBox,
                passwordBox,
                createAccountBtn,
                exitBtn);

        // Final layout
        mainContainer.getChildren().add(signUpPanel);

        Scene signUpScene = new Scene(mainContainer, 1925, 1000);
        stage.setScene(signUpScene);
        stage.setMaximized(true);
        stage.setTitle("Account Creation");

        return signUpScene;
    }

    private Scene buildDeleteScene(Stage stage) {
        // Background container
        StackPane mainContainer = new StackPane();
        mainContainer.setStyle(
                "-fx-background-color: #2C3E50; " +
                        "-fx-background-image: url('images/music-notes.png'); " +
                        "-fx-background-size: 200px;");

        // Login panel with glass effect
        VBox delPanel = new VBox(25);
        delPanel.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 40;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);");
        delPanel.setMaxWidth(450);
        delPanel.setAlignment(Pos.CENTER);

        // Logo
        ImageView logo = new ImageView(new Image("images/logo!.png"));
        logo.setFitWidth(250);
        logo.setFitHeight(250);
        logo.setPreserveRatio(true);

        // Title
        Text title = new Text("Instruments Online Market");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setFill(Color.WHITE);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 2);");

        // Welcome message
        Label welcomeLabel = new Label("Welcome to the Music World! 🎼");
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16; -fx-font-style: italic;");

        // Username field
        HBox usernameBox = new HBox(15);
        TextField userField = new TextField();
        userField.setPromptText("Enter your username");
        userField.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.9);" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 12;" +
                        "-fx-font-size: 14;" +
                        "-fx-prompt-text-fill: #666;");
        userField.setPrefWidth(300);
        Label userIcon = new Label("👤");
        userIcon.setStyle("-fx-font-size: 25;");
        usernameBox.getChildren().addAll(userIcon, userField);
        usernameBox.setAlignment(Pos.CENTER_LEFT);

        // Password field and toggle visibility
        HBox passwordBox = new HBox(15);
        PasswordField passField = new PasswordField();
        TextField passTextField = new TextField();
        passField.setPromptText("Enter your password");
        passTextField.setPromptText("Enter your password");

        for (TextField field : new TextField[] { passField, passTextField }) {
            field.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.9);" +
                            "-fx-background-radius: 10;" +
                            "-fx-padding: 12;" +
                            "-fx-font-size: 14;" +
                            "-fx-prompt-text-fill: #666;");
            field.setPrefWidth(300);
        }

        passTextField.setVisible(false);
        passTextField.setManaged(false);
        passField.textProperty().bindBidirectional(passTextField.textProperty());

        Label passIcon = new Label("🔒");
        passIcon.setStyle("-fx-font-size: 24;");
        Button toggleEyeBtn = new Button("🎵");
        toggleEyeBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 18;");
        toggleEyeBtn.setOnAction(e -> {
            boolean isHidden = passField.isVisible();
            passField.setVisible(!isHidden);
            passField.setManaged(!isHidden);
            passTextField.setVisible(isHidden);
            passTextField.setManaged(isHidden);
            toggleEyeBtn.setText(isHidden ? "🎼" : "🎵");
        });

        passwordBox.getChildren().addAll(passIcon, passField, passTextField, toggleEyeBtn);
        passwordBox.setAlignment(Pos.CENTER_LEFT);

        // Delete Account Button
        Button deleteBtn = new Button("Delete Account 🗑️");
        deleteBtn.setStyle(
                "-fx-background-color: #E74C3C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16;" +
                        "-fx-padding: 15 40;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle(
                "-fx-background-color: #C0392B;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16;" +
                        "-fx-padding: 15 40;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"));
        deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle(
                "-fx-background-color: #E74C3C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16;" +
                        "-fx-padding: 15 40;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"));

        // Key Events for Enter
        userField.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("ENTER")) {
                passField.requestFocus();
            }
        });

        passField.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("ENTER")) {
                deleteBtn.fire();
            }
        });

        passTextField.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("ENTER")) {
                deleteBtn.fire();
            }
        });

        deleteBtn.setOnAction(e -> {
            String delUsername = userField.getText();
            String delPassword = passTextField.getText();

            if (delUsername.isEmpty() || delPassword.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Missing Information");
                alert.setHeaderText(null);
                alert.setContentText("Please enter both username and password.");
                alert.showAndWait();
            } else {
                boolean deleted = User.DeleteUser(delUsername, delPassword);
                if (deleted) {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Success");
                    alert.setHeaderText(null);
                    alert.setContentText("Account deleted successfully.");
                    alert.showAndWait();
                    stage.setScene(buildLoginScene(stage));
                } else {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error");
                    alert.setHeaderText(null);
                    alert.setContentText("Invalid credentials or user not found.");
                    alert.showAndWait();
                }
            }
        });
        // Exit Button
        Button exitBtn = new Button("Return to Login 🎭");
        exitBtn.setStyle(
                "-fx-background-color: #95A5A6;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 12 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");
        exitBtn.setMaxWidth(Double.MAX_VALUE);
        exitBtn.setOnAction(e -> buildLoginScene(stage));

        // Add components to panel
        delPanel.getChildren().addAll(
                logo,
                title,
                welcomeLabel,
                usernameBox,
                passwordBox,
                deleteBtn,
                exitBtn);

        mainContainer.getChildren().add(delPanel);

        Scene deleteScene = new Scene(mainContainer, 1925, 1000);
        stage.setScene(deleteScene);
        stage.setMaximized(true);
        stage.setTitle("Account Deletion");

        return deleteScene;
    }

    // Show categories after login
    private void showCategoriesPane(Stage stage) {
        // Create main container
        StackPane mainContainer = new StackPane();
        mainContainer
                .setStyle("-fx-background-color: linear-gradient(to bottom right,rgb(74, 77, 109),rgb(72, 91, 114));");

        // Create a panel for categories
        VBox categoriesPanel = new VBox(30);
        categoriesPanel.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 40;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);");

        // Title
        Label title = new Label("Explore Musical Instruments");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 2);");

        // Welcome message
        Label welcomeLabel = new Label("Choose Your Musical Journey 🎵");
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 18; -fx-font-style: italic;");
        welcomeLabel.setAlignment(Pos.CENTER);

        // Create category boxes with hover effects
        HBox categoryBox = new HBox(30);
        categoryBox.setAlignment(Pos.CENTER);
        categoryBox.setPadding(new Insets(20));

        HBox categoryBox2 = new HBox(30);
        categoryBox2.setAlignment(Pos.CENTER);
        categoryBox2.setPadding(new Insets(20));

        // Style for category buttons
        String buttonStyle = "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                "-fx-background-radius: 15;" +
                "-fx-border-radius: 15;" +
                "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                "-fx-border-width: 2;" +
                "-fx-padding: 20;" +
                "-fx-cursor: hand;";

        String buttonHoverStyle = "-fx-background-color: rgba(255, 255, 255, 0.2);" +
                "-fx-background-radius: 15;" +
                "-fx-border-radius: 15;" +
                "-fx-border-color: rgba(255, 255, 255, 0.3);" +
                "-fx-border-width: 2;" +
                "-fx-padding: 20;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(255,255,255,0.3), 10, 0, 0, 0);";

        ArrayList<Category> categories = Category.loadCategoriesFromFile("Categories.txt");

        // Create category buttons and labels dynamically
        for (Category category : categories) {
            // Create label for each category
            Label categoryLabel = new Label(category.getCategoryName() + " 🎶");
            categoryLabel.setStyle(
                    "-fx-text-fill: white;" +
                            "-fx-font-size: 20px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-font-family: 'Trebuchet MS';" +
                            "-fx-effect: dropshadow(gaussian, white, 1, 0.8, 0, 0);");

            // Create image for each category
            ImageView categoryImage = new ImageView(new Image("images/" + category.getCategoryImage()));
            categoryImage.setFitWidth(180);
            categoryImage.setFitHeight(180);

            // Create button for category
            Button categoryButton = new Button();
            categoryButton.setGraphic(categoryImage);
            categoryButton.setStyle(buttonStyle);
            categoryButton.setOnMouseEntered(e -> categoryButton.setStyle(buttonHoverStyle));
            categoryButton.setOnMouseExited(e -> categoryButton.setStyle(buttonStyle));

            categoryButton.setOnAction(e -> showProductsByCategory(stage, category.getCategoryName()));

            // Create a VBox for category (Label + Button)
            VBox categoryBoxElement = new VBox(10, categoryLabel, categoryButton);
            categoryBoxElement.setAlignment(Pos.CENTER);

            // Add the category box element to the respective row
            if (categoryBox.getChildren().size() < 3) {
                categoryBox.getChildren().add(categoryBoxElement);
            } else {
                categoryBox2.getChildren().add(categoryBoxElement);
            }
        }

        // Navigation buttons container
        HBox navigationBox = new HBox(20);
        navigationBox.setAlignment(Pos.CENTER);
        navigationBox.setPadding(new Insets(20));

        // Cart button with musical theme
        Button cart = new Button("View Collection 🛒");
        cart.setStyle(
                "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 12 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");

        // Featured Products button
        Button featuredProductsBtn = new Button("Featured Instruments 🎵");
        featuredProductsBtn.setStyle(
                "-fx-background-color: #FF9800;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 12 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");

        // Logout button with musical theme
        Button backBtn = new Button("Exit Stage 🎭");
        backBtn.setStyle(
                "-fx-background-color: #E74C3C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 12 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");

        navigationBox.getChildren().addAll(backBtn, featuredProductsBtn, cart);

        // Add categories to their respective boxes
        categoriesPanel.getChildren().addAll(
                title,
                welcomeLabel,
                categoryBox,
                categoryBox2,
                navigationBox);
        categoriesPanel.setAlignment(Pos.CENTER);

        // Add the panel to the main container
        mainContainer.getChildren().add(categoriesPanel);

        // Set up button actions for cart and other buttons
        cart.setOnAction(e -> showCartScene(stage));
        featuredProductsBtn.setOnAction(e -> stage.setScene(buildRandomProductsPage(stage)));
        backBtn.setOnAction(e -> stage.setScene(buildLoginScene(stage)));

        Scene scene = new Scene(mainContainer, 1925, 1000);
        stage.setMaximized(true);
        stage.setScene(scene);
    }

    private void showCartScene(Stage stage) {

        // Create main container with musical note background pattern
        BorderPane mainContainer = new BorderPane();
        mainContainer.setStyle(
                "-fx-background-color: #2C3E50; -fx-background-size: 200px; -fx-background-opacity: 0.1;");

        // Create the 'Sign In or logout' button and position it at the top right
        Button signInBtn = new Button("Logout/Switch Account 🎵");

        signInBtn.setStyle(
                "-fx-background-color: #E74C3C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 12 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");
        signInBtn.setOnAction(e -> stage.setScene(buildLoginScene(stage)));

        // Create a spacer region to push the button to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(spacer, signInBtn);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_RIGHT);

        // Glass-morphism cart panel
        VBox cartPanel = new VBox(25);
        cartPanel.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 40;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);");
        cartPanel.setAlignment(Pos.CENTER);

        // Title and welcome
        Text title = new Text("Your Musical Collection");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setFill(Color.WHITE);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 2);");

        Label welcomeLabel = new Label("Your Selected Instruments 🎼");
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16; -fx-font-style: italic;");
        welcomeLabel.setAlignment(Pos.CENTER);

        // Back button
        Button backBtn = new Button("← Back to Categories");
        backBtn.setStyle(
                "-fx-background-color: #E74C3C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 12 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");
        backBtn.setOnAction(e -> showCategoriesPane(stage));

        // Clean Cart button
        Button cleanCartBtn = new Button("Clean Cart 🗑️");
        cleanCartBtn.setStyle(
                "-fx-background-color: #E74C3C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 12 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");
        cleanCartBtn.setOnAction(e -> {
            if (!currentUser.getUserCart().isEmpty()) {
                Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                confirmAlert.setTitle("Clean Cart");
                confirmAlert.setHeaderText("Are you sure you want to clean your cart?");
                confirmAlert.setContentText("This action cannot be undone.");

                Optional<ButtonType> result = confirmAlert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    currentUser.clearCart();
                    showCartScene(stage); // Refresh the cart scene
                }
            } else {
                showAlert(Alert.AlertType.INFORMATION, "Empty Cart", "Your cart is already empty!");
            }
        });

        // Create an HBox to hold both buttons
        HBox buttonBox = new HBox(20); // 20 is the spacing between buttons
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(backBtn, cleanCartBtn);

        // Cart items container
        VBox cartItems = new VBox(20);
        cartItems.setAlignment(Pos.CENTER);
        final double[] totalPrice = { 0 };

        String cartItemStyle = "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                "-fx-background-radius: 15;" +
                "-fx-border-radius: 15;" +
                "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                "-fx-border-width: 2;" +
                "-fx-padding: 20;";

        for (Product item : currentUser.getUserCart()) {
            HBox itemBox = new HBox(20);
            itemBox.setStyle(cartItemStyle);
            itemBox.setAlignment(Pos.CENTER_LEFT);

            ImageView productImageView = new ImageView(new Image("images/" + item.getProductImage()));
            productImageView.setFitWidth(150);
            productImageView.setPreserveRatio(true);

            VBox detailsBox = new VBox(10);
            Label nameLabel = new Label(item.getProductName());
            nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
            nameLabel.setTextFill(Color.WHITE);

            Label priceLabel = new Label(String.format("Price: $%.2f", item.getProductPrice()));
            priceLabel.setFont(Font.font("Arial", 16));
            priceLabel.setTextFill(Color.WHITE);

            Label madeIn = new Label("Made in: " + item.getMadeIn());
            madeIn.setFont(Font.font("Arial", 16));
            madeIn.setTextFill(Color.WHITE);

            Label quantityLabel = new Label("Quantity: " + item.getQuantity());
            quantityLabel.setFont(Font.font("Arial", 14));
            quantityLabel.setTextFill(Color.WHITE);

            detailsBox.getChildren().addAll(nameLabel, priceLabel, madeIn, quantityLabel);

            Button removeBtn = new Button("Remove 🗑️");
            removeBtn.setStyle(
                    "-fx-background-color: #E74C3C;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 14;" +
                            "-fx-padding: 10 20;" +
                            "-fx-background-radius: 8;" +
                            "-fx-cursor: hand;");
            removeBtn.setOnAction(e -> {
                removeFromCart(item);
                showCartScene(stage); // refresh the cart
            });

            itemBox.getChildren().addAll(productImageView, detailsBox, removeBtn);
            cartItems.getChildren().add(itemBox);
            totalPrice[0] += item.getProductPrice() * item.getQuantity();
        }

        Label totalLabel = new Label(String.format("Total: $%.2f", totalPrice[0]));
        totalLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        totalLabel.setTextFill(Color.WHITE);
        totalLabel.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 2);");

        if (currentUser.getUserCart().isEmpty()) {
            Label emptyCartLabel = new Label("Your cart is empty 🎵");
            emptyCartLabel.setFont(Font.font("Arial", 18));
            emptyCartLabel.setTextFill(Color.WHITE);
            cartItems.getChildren().add(emptyCartLabel);
        }

        // Overlay for HarmoniPay payment
        StackPane overlayPane = new StackPane();
        overlayPane.setPrefSize(800, 900);
        overlayPane.setStyle("-fx-background-color: rgba(44,62,80,0.7);");
        overlayPane.setVisible(false);

        VBox paymentPanel = new VBox(30);
        paymentPanel.setAlignment(Pos.CENTER);
        paymentPanel.setMaxWidth(400);
        paymentPanel.setStyle(
                "-fx-background-color: rgba(255,255,255,0.18);" +
                        "-fx-background-radius: 30;" +
                        "-fx-border-radius: 30;" +
                        "-fx-border-color: #8e44ad;" +
                        "-fx-border-width: 3;" +
                        "-fx-padding: 40 40 40 40;" +
                        "-fx-effect: dropshadow(gaussian, #8e44ad, 20, 0.2, 0, 8);");

        Label musicIcon = new Label("🎶");
        musicIcon.setStyle("-fx-font-size: 48;");
        Label paymentTitle = new Label("Pay with HarmoniPay");
        paymentTitle.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 28));
        paymentTitle.setTextFill(Color.web("#8e44ad"));
        paymentTitle.setStyle("-fx-effect: dropshadow(gaussian, #fff, 8, 0.2, 0, 2);");
        Label subtitle = new Label("A unique, secure, and musical way to pay!");
        subtitle.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 16));
        subtitle.setTextFill(Color.web("#FFFFFF"));
        subtitle.setStyle("-fx-font-style: italic;");

        TextField harmoniPayIdField = new TextField();
        harmoniPayIdField.setPromptText("XXXX-XXXX-XXXX");
        harmoniPayIdField.setStyle("-fx-background-color: rgba(255,255,255,0.95);" + "-fx-background-radius: 12;"
                + "-fx-font-size: 16;" + "-fx-padding: 14;" + "-fx-border-color: #8e44ad;" + "-fx-border-width: 2;");
        Button payBtn = new Button("Complete Payment 🎵"); // Add Enter key handler for the HarmoniPay ID field
                                                           // harmoniPayIdField.setOnKeyPressed(e -> { if
                                                           // (e.getCode().toString().equals("ENTER")) { payBtn.fire();
                                                           // } });
        payBtn.setStyle(
                "-fx-background-color: #8e44ad;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18;" +
                        "-fx-padding: 16 50;" +
                        "-fx-background-radius: 16;" +
                        "-fx-cursor: hand;");

        // Add Enter key handler for the payment button
        harmoniPayIdField.setOnKeyPressed(e -> {
            if (e.getCode().toString().equals("ENTER")) {
                payBtn.fire();
            }
        });

        payBtn.setOnAction(e -> {
            String harmoniPayId = harmoniPayIdField.getText().trim();
            if (harmoniPayId.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Missing HarmoniPay ID",
                        "Please enter your HarmoniPay ID to proceed.");
                return;
            }
            if (!harmoniPayId.matches("\\d{12}")) {
                showAlert(Alert.AlertType.WARNING, "Invalid HarmoniPay ID",
                        "HarmoniPay ID must be exactly 12 digits.");
                return;
            }
            showAlert(Alert.AlertType.INFORMATION, "Payment Successful",
                    "Thank you for your purchase!\nPaid with HarmoniPay ID: " + harmoniPayId);

            try (PrintWriter out = new PrintWriter(new FileWriter("bill.txt"))) {
                out.println("User Name: " + currentUser.getUsername());
                out.println("Total: " + totalPrice[0]);
                out.println("Products Purchased: ");
                for (Product item : currentUser.getUserCart()) {
                    out.println(
                            item.getProductName() + "- Price:" + item.getProductPrice() + " x" + item.getQuantity());
                }
                out.println("Payment ID: " + harmoniPayId);
                out.print("Date of Payment: " + new Date());

            } catch (IOException eve) {
                System.err.println("Error: Unable to write to file.");
                eve.printStackTrace();
            }
            currentUser.clearCart(); // Clear the cart and save also in the cart.txt (cleared)
            overlayPane.setVisible(false);
            showCredits(stage); // Show credits instead of going back to cart scene
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle(
                "-fx-background-color: #fff;" +
                        "-fx-text-fill: #8e44ad;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 10 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #8e44ad;" +
                        "-fx-border-width: 2;");
        cancelBtn.setOnAction(e -> overlayPane.setVisible(false));

        paymentPanel.getChildren().addAll(musicIcon, paymentTitle, subtitle, harmoniPayIdField, payBtn, cancelBtn);
        overlayPane.getChildren().add(paymentPanel);

        Button showPaymentBtn = new Button("Pay with HarmoniPay 🎶");
        showPaymentBtn.setStyle(
                "-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-size: 18; -fx-padding: 16 50; -fx-background-radius: 12; -fx-cursor: hand;");
        if (currentUser.getUserCart().isEmpty()) {
            showPaymentBtn.setVisible(false);
        } else if (isLoggedIn) {
            showPaymentBtn.setOnAction(e -> overlayPane.setVisible(true));
        }

        // Add elements to the cart panel
        cartPanel.getChildren().addAll(
                title,
                welcomeLabel,
                cartItems,
                totalLabel,
                showPaymentBtn,
                buttonBox); // Add the buttonBox instead of just backBtn

        // ScrollPane for cart panel only
        ScrollPane scrollPane = new ScrollPane(cartPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // Stack overlay on top of scroll content
        StackPane centerStack = new StackPane(scrollPane, overlayPane);

        // Set layout
        mainContainer.setTop(topBar);
        mainContainer.setCenter(centerStack);

        // Final scene setup
        Scene scene = new Scene(mainContainer, 1920, 1000);
        stage.setMaximized(true);
        stage.setScene(scene);
    }

    public static void removeFromCart(Product product) {
        if (currentUser != null && currentUser.getUserCart().contains(product)) {
            currentUser.removeFromCart(product);
        }
    }

    private void showProductsByCategory(Stage stage, String category) {
        // Create main container with musical note background pattern
        StackPane mainContainer = new StackPane();
        mainContainer.setStyle(
                "-fx-background-color: #2C3E50; -fx-background-image: url('images/music-notes.png'); -fx-background-size: 200px; -fx-background-opacity: 0.1;");

        // Create a glass-morphism effect panel
        VBox productsPanel = new VBox(25);
        productsPanel.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 40;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);");

        // Title
        Text title = new Text(category + " Collection");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setFill(Color.WHITE);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 2);");

        // Welcome message with musical note
        Label welcomeLabel = new Label("Explore Our " + category + " 🎼");
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16; -fx-font-style: italic;");
        welcomeLabel.setAlignment(Pos.CENTER);

        // Back button with musical theme
        Button backBtn = new Button("← Back to Categories");
        backBtn.setStyle(
                "-fx-background-color: #E74C3C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 12 30;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;");
        backBtn.setOnAction(e -> showCategoriesPane(stage));

        // Products container
        VBox productsContainer = new VBox(20);
        productsContainer.setAlignment(Pos.CENTER);

        // Load products from file
        ArrayList<Product> products = Product.loadProductsFromFile("Products.txt");
        if (products != null) {
            // Filter products by category
            ArrayList<Product> categoryProducts = new ArrayList<>();
            for (Product product : products) {
                if (product.getCategory().equals(category)) {
                    categoryProducts.add(product);
                }
            }

            // Display products
            for (Product product : categoryProducts) {
                // Create product display with glass-morphism effect
                HBox productHBox = new HBox(20);
                productHBox.setAlignment(Pos.CENTER_LEFT);
                productHBox.setPadding(new Insets(20));
                productHBox.setStyle(
                        "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                                "-fx-background-radius: 15;" +
                                "-fx-border-radius: 15;" +
                                "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                                "-fx-border-width: 2;" +
                                "-fx-padding: 20;");

                // Product Image
                ImageView productImageView = new ImageView(new Image("images/" + product.getProductImage()));
                productImageView.setFitWidth(200);
                productImageView.setPreserveRatio(true);
                productImageView.setStyle("-fx-background-radius: 10;");

                // Product Details
                VBox detailsBox = new VBox(10);
                Label nameLabel = new Label(product.getProductName());
                nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
                nameLabel.setTextFill(Color.WHITE);

                Label priceLabel = new Label(String.format("Price: $%.2f", product.getProductPrice()));
                priceLabel.setFont(Font.font("Arial", 16));
                priceLabel.setTextFill(Color.WHITE);

                Label madeInLabel = new Label("Made in: " + product.getMadeIn());
                madeInLabel.setFont(Font.font("Arial", 14));
                madeInLabel.setTextFill(Color.WHITE);

                detailsBox.getChildren().addAll(nameLabel, priceLabel, madeInLabel);

                // Add to Cart Button
                Button addToCartBtn = new Button("Add to Cart 🛒");
                addToCartBtn.setStyle(
                        "-fx-background-color: #4CAF50;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 14;" +
                                "-fx-padding: 10 20;" +
                                "-fx-background-radius: 8;" +
                                "-fx-cursor: hand;");

                // Add quantity spinner
                Spinner<Integer> quantitySpinner = new Spinner<>(1, 100, 1);
                quantitySpinner.setStyle(
                        "-fx-background-color: rgba(255, 255, 255, 0.9);" +
                                "-fx-background-radius: 8;");

                addToCartBtn.setOnAction(e -> {
                    int quantityToAdd = quantitySpinner.getValue();
                    boolean found = false;

                    for (Product p : currentUser.getUserCart()) {
                        if (p.getProductName().equals(product.getProductName())) {
                            p.setQuantity(p.getQuantity() + quantityToAdd);
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        Product itemToCart = new Product(
                                product.getCategory(),
                                product.getProductName(),
                                product.getProductImage(),
                                product.getProductPrice(),
                                product.getMadeIn());
                        itemToCart.setQuantity(quantityToAdd);
                        currentUser.addToCart(itemToCart);
                    }

                    // Set dark pressed style
                    addToCartBtn.setStyle("-fx-background-color: #2E6A30;" +
                            "-fx-text-fill: white;" +
                            "-fx-font-size: 14;" +
                            "-fx-padding: 10 20;" +
                            "-fx-background-radius: 8;" +
                            "-fx-cursor: hand;");

                    // Revert to normal style after delay
                    PauseTransition pause = new PauseTransition(Duration.seconds(0.2));
                    pause.setOnFinished(event -> {
                        addToCartBtn.setStyle("-fx-background-color: #4CAF50;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 14;" +
                                "-fx-padding: 10 20;" +
                                "-fx-background-radius: 8;" +
                                "-fx-cursor: hand;");
                    });
                    pause.play();
                });
                // Play Sound Button
                Button soundButton = new Button("Play Sound 🎵");
                // Initial style
                String normalStyle = "-fx-background-color: rgb(83, 156, 216);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 10 20;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;";

                String pressedStyle = "-fx-background-color:rgb(33, 75, 109);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14;" +
                        "-fx-padding: 10 20;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;";

                soundButton.setStyle(normalStyle);
                String soundFile = product.getProductName().toLowerCase().replaceAll("\\s+", "") + ".wav";

                soundButton.setOnAction(e -> {
                    try {
                        // Stop currently playing sound if any
                        if (currentlyPlayingSound != null) {
                            currentlyPlayingSound.stop();
                        }

                        AudioClip sound = new AudioClip(
                                getClass().getResource("Audios/" + soundFile).toString());
                        sound.play();
                        currentlyPlayingSound = sound;

                        // Change to pressed style
                        soundButton.setStyle(pressedStyle);

                        // Revert to normal style after delay
                        PauseTransition pause = new PauseTransition(Duration.seconds(0.2));
                        pause.setOnFinished(event -> soundButton.setStyle(normalStyle));
                        pause.play();
                    } catch (Exception ex) {
                        showAlert(Alert.AlertType.ERROR, "Error", "Sound file not found for this product.");
                    }
                });

                // Add all elements to the product box
                productHBox.getChildren().addAll(
                        productImageView,
                        detailsBox,
                        addToCartBtn,
                        quantitySpinner,
                        soundButton);
                productsContainer.getChildren().add(productHBox);
            }

            // No products message
            if (categoryProducts.isEmpty()) {
                Label noProductsLabel = new Label("No products available in this category 🎵");
                noProductsLabel.setFont(Font.font("Arial", 18));
                noProductsLabel.setTextFill(Color.WHITE);
                productsContainer.getChildren().add(noProductsLabel);
            }
        }

        // Create scrollable area for products
        ScrollPane scrollPane = new ScrollPane(productsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        // Add all elements to the products panel
        productsPanel.getChildren().addAll(
                title,
                welcomeLabel,
                scrollPane,
                backBtn);
        productsPanel.setAlignment(Pos.CENTER);

        // Add the panel to the main container
        mainContainer.getChildren().add(productsPanel);

        Scene scene = new Scene(mainContainer, 1925, 1000);

        // oringalScen.setRoot();
        stage.setMaximized(true);
        stage.setScene(scene);
    }

    private void showCredits(Stage stage) {
        // Create main container with musical note background
        StackPane mainContainer = new StackPane();
        mainContainer.setStyle(
                "-fx-background-color: #2C3E50;" +
                        "-fx-background-size: 200px;");

        // Credits panel with glass morphism effect
        VBox creditsPanel = new VBox(30);
        creditsPanel.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-border-width: 2;" +
                        "-fx-padding: 40;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);");
        creditsPanel.setMaxWidth(1000);
        creditsPanel.setAlignment(Pos.CENTER);

        // Title with musical theme
        Text title = new Text("Credits 🎵");
        title.setFont(Font.font("Lucida Calligraphy", FontWeight.BOLD, 48));
        title.setFill(Color.WHITE);
        title.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 10, 0, 0, 2);");

        // Subtitle
        Text subtitle = new Text("Thank you for shopping with us! 🎼");
        subtitle.setFont(Font.font("Lucida Calligraphy", 24));
        subtitle.setFill(Color.WHITE);
        subtitle.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 5, 0, 0, 1);");

        // Developers section with animation
        VBox developersBox = new VBox(20);
        developersBox.setAlignment(Pos.CENTER);

        Text devTitle = new Text("Developed with ❤️ by:");
        devTitle.setFont(Font.font("Lucida Calligraphy", FontWeight.BOLD, 28));
        devTitle.setFill(Color.WHITE);

        // Developer information with photos
        String[][] developers = {
                { "Khader Jaraysa 🎸", "Khader.png" },
                { "Basil Rishmawi 🎹", "Basil-Rishmawi.png" },
                { "Chris Shatleh 🎺", "Chris.png" }
        };

        // Create a grid for developer cards
        GridPane devGrid = new GridPane();
        devGrid.setHgap(50); // Increased spacing between cards
        devGrid.setVgap(30);
        devGrid.setAlignment(Pos.CENTER);

        // Calculate positions to center three cards
        for (int i = 0; i < developers.length; i++) {
            String[] dev = developers[i];
            // Create developer card
            VBox devCard = new VBox(15);
            devCard.setAlignment(Pos.CENTER);
            devCard.setStyle(
                    "-fx-background-color: rgba(255, 255, 255, 0.1);" +
                            "-fx-background-radius: 15;" +
                            "-fx-border-radius: 15;" +
                            "-fx-border-color: rgba(255, 255, 255, 0.2);" +
                            "-fx-border-width: 1;" +
                            "-fx-padding: 20;");

            // Developer photo
            ImageView photoView = new ImageView(new Image("images/" + dev[1]));
            photoView.setFitWidth(200);
            photoView.setFitHeight(200);
            photoView.setPreserveRatio(true);

            // Create a circle shape for clipping
            Circle clip = new Circle();
            clip.setRadius(100);
            clip.setCenterX(100);
            clip.setCenterY(100);
            photoView.setClip(clip);

            // Create a circle shape for the border
            Circle border = new Circle();
            border.setRadius(100);
            border.setStroke(Color.WHITE);
            border.setStrokeWidth(3);
            border.setFill(Color.TRANSPARENT);

            // Photo container with the circular border
            StackPane photoContainer = new StackPane();
            photoContainer.getChildren().addAll(photoView, border);
            photoContainer.setMaxWidth(200);
            photoContainer.setMaxHeight(200);
            photoContainer.setMinWidth(200);
            photoContainer.setMinHeight(200);

            // Center the photo in the container
            StackPane.setAlignment(photoView, Pos.CENTER);
            StackPane.setAlignment(border, Pos.CENTER);

            // Developer name
            Text devName = new Text(dev[0]);
            devName.setFont(Font.font("Lucida Calligraphy", 20));
            devName.setFill(Color.WHITE);
            devName.setTextAlignment(TextAlignment.CENTER);

            devCard.getChildren().addAll(photoContainer, devName);
            devCard.setOpacity(0); // Start invisible for animation

            // Add card to grid - all in one row
            devGrid.add(devCard, i, 0);

            // Create fade-in animation
            FadeTransition fadeIn = new FadeTransition(Duration.seconds(1), devCard);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.setDelay(Duration.seconds(i * 0.5)); // Stagger the animations
            fadeIn.play();
        }

        // Continue button
        Button continueBtn = new Button("Continue Shopping 🛒");
        continueBtn.setStyle(
                "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18;" +
                        "-fx-padding: 15 40;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;" +
                        "-fx-font-family: 'Lucida Calligraphy';");

        continueBtn.setOnAction(e -> showCartScene(stage));

        // Add hover effect
        continueBtn.setOnMouseEntered(e -> continueBtn.setStyle(
                "-fx-background-color: #45a049;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18;" +
                        "-fx-padding: 15 40;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;" +
                        "-fx-font-family: 'Lucida Calligraphy';"));

        continueBtn.setOnMouseExited(e -> continueBtn.setStyle(
                "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18;" +
                        "-fx-padding: 15 40;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;" +
                        "-fx-font-family: 'Lucida Calligraphy';"));

        // Add all elements to the credits panel
        developersBox.getChildren().addAll(devTitle, devGrid);
        creditsPanel.getChildren().addAll(title, subtitle, developersBox, continueBtn);

        // Create a scale transition for the panel
        ScaleTransition scaleTransition = new ScaleTransition(Duration.seconds(0.5), creditsPanel);
        scaleTransition.setFromX(0.5);
        scaleTransition.setFromY(0.5);
        scaleTransition.setToX(1);
        scaleTransition.setToY(1);
        scaleTransition.play();

        mainContainer.getChildren().add(creditsPanel);

        Scene scene = new Scene(mainContainer, 1925, 1000);
        stage.setScene(scene);
        stage.setMaximized(true);
    }

    // Helper method to show alerts
    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}