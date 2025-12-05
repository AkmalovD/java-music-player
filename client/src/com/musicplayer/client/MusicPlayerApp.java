package com.musicplayer.client;

import com.musicplayer.models.Track;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.io.File;
import java.util.List;
import java.util.Optional;

/**
 * JavaFX Music Player Client Application
 */
public class MusicPlayerApp extends Application {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8888;
    
    private NetworkClient networkClient;
    private MusicPlayerController playerController;
    
    // UI Components
    private ListView<Track> libraryListView;
    private ListView<Track> queueListView;
    private ListView<Track> stackListView;
    private Label currentTrackLabel;
    private Label statusLabel;
    private Button playPauseButton;
    private Button stopButton;
    private Button nextButton;
    private ProgressBar progressBar;
    private Slider volumeSlider;
    private Label timeLabel;
    
    @Override
    public void start(Stage primaryStage) {
        playerController = new MusicPlayerController();
        networkClient = new NetworkClient(SERVER_HOST, SERVER_PORT);
        
        // Setup player listeners
        setupPlayerListeners();
        
        // Build UI
        BorderPane root = new BorderPane();
        root.setTop(createMenuBar());
        root.setCenter(createMainContent());
        root.setBottom(createPlayerControls());
        
        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        
        primaryStage.setTitle("Music Player - JavaFX Client");
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> {
            cleanup();
        });
        primaryStage.show();
        
        // Auto-connect to server
        connectToServer();
    }
    
    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();
        
        // File menu
        Menu fileMenu = new Menu("File");
        MenuItem connectItem = new MenuItem("Connect to Server");
        connectItem.setOnAction(e -> connectToServer());
        MenuItem disconnectItem = new MenuItem("Disconnect");
        disconnectItem.setOnAction(e -> disconnectFromServer());
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> {
            cleanup();
            Platform.exit();
        });
        fileMenu.getItems().addAll(connectItem, disconnectItem, new SeparatorMenuItem(), exitItem);
        
        // Help menu
        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> showAboutDialog());
        helpMenu.getItems().add(aboutItem);
        
        menuBar.getMenus().addAll(fileMenu, helpMenu);
        return menuBar;
    }
    
    private Node createMainContent() {
        HBox mainContent = new HBox(10);
        mainContent.setPadding(new Insets(10));
        
        // Library section
        VBox libraryBox = createLibrarySection();
        
        // Queue section
        VBox queueBox = createQueueSection();
        
        // Stack section
        VBox stackBox = createStackSection();
        
        mainContent.getChildren().addAll(libraryBox, queueBox, stackBox);
        HBox.setHgrow(libraryBox, Priority.ALWAYS);
        HBox.setHgrow(queueBox, Priority.ALWAYS);
        HBox.setHgrow(stackBox, Priority.ALWAYS);
        
        return mainContent;
    }
    
    private VBox createLibrarySection() {
        VBox box = new VBox(5);
        box.setPadding(new Insets(5));
        
        Label titleLabel = new Label("Music Library");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        
        libraryListView = new ListView<>();
        libraryListView.setCellFactory(lv -> new TrackListCell());
        VBox.setVgrow(libraryListView, Priority.ALWAYS);
        
        Button addToQueueBtn = new Button("Add to Queue");
        addToQueueBtn.setMaxWidth(Double.MAX_VALUE);
        addToQueueBtn.setOnAction(e -> addSelectedToQueue());
        
        Button addToStackBtn = new Button("Play Next (Priority)");
        addToStackBtn.setMaxWidth(Double.MAX_VALUE);
        addToStackBtn.setOnAction(e -> addSelectedToStack());
        
        Button playNowBtn = new Button("Play Now");
        playNowBtn.setMaxWidth(Double.MAX_VALUE);
        playNowBtn.setOnAction(e -> playSelectedTrack());
        
        Button refreshBtn = new Button("Refresh Library");
        refreshBtn.setMaxWidth(Double.MAX_VALUE);
        refreshBtn.setOnAction(e -> refreshLibrary());
        
        box.getChildren().addAll(titleLabel, libraryListView, 
                                 playNowBtn, addToQueueBtn, addToStackBtn, refreshBtn);
        return box;
    }
    
    private VBox createQueueSection() {
        VBox box = new VBox(5);
        box.setPadding(new Insets(5));
        
        Label titleLabel = new Label("Standard Queue (FIFO)");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        
        queueListView = new ListView<>();
        queueListView.setCellFactory(lv -> new TrackListCell());
        VBox.setVgrow(queueListView, Priority.ALWAYS);
        
        Button removeBtn = new Button("Remove Selected");
        removeBtn.setMaxWidth(Double.MAX_VALUE);
        removeBtn.setOnAction(e -> removeFromQueue());
        
        Button clearBtn = new Button("Clear Queue");
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setOnAction(e -> clearQueue());
        
        box.getChildren().addAll(titleLabel, queueListView, removeBtn, clearBtn);
        return box;
    }
    
    private VBox createStackSection() {
        VBox box = new VBox(5);
        box.setPadding(new Insets(5));
        
        Label titleLabel = new Label("Play Next (LIFO Priority)");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        
        stackListView = new ListView<>();
        stackListView.setCellFactory(lv -> new TrackListCell());
        VBox.setVgrow(stackListView, Priority.ALWAYS);
        
        Button removeBtn = new Button("Remove Selected");
        removeBtn.setMaxWidth(Double.MAX_VALUE);
        removeBtn.setOnAction(e -> removeFromStack());
        
        Button clearBtn = new Button("Clear Stack");
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setOnAction(e -> clearStack());
        
        box.getChildren().addAll(titleLabel, stackListView, removeBtn, clearBtn);
        return box;
    }
    
    private Node createPlayerControls() {
        VBox controlBox = new VBox(10);
        controlBox.setPadding(new Insets(10));
        controlBox.setStyle("-fx-background-color: #f0f0f0;");
        
        // Current track display
        currentTrackLabel = new Label("No track playing");
        currentTrackLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        currentTrackLabel.setAlignment(Pos.CENTER);
        currentTrackLabel.setMaxWidth(Double.MAX_VALUE);
        
        // Progress bar and time
        HBox progressBox = new HBox(10);
        progressBox.setAlignment(Pos.CENTER);
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(600);
        timeLabel = new Label("0:00 / 0:00");
        progressBox.getChildren().addAll(progressBar, timeLabel);
        
        // Control buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        
        stopButton = new Button("⏹ Stop");
        stopButton.setOnAction(e -> playerController.stopPlayback());
        
        playPauseButton = new Button("▶ Play");
        playPauseButton.setOnAction(e -> togglePlayPause());
        
        nextButton = new Button("⏭ Next");
        nextButton.setOnAction(e -> playerController.playNext());
        
        buttonBox.getChildren().addAll(stopButton, playPauseButton, nextButton);
        
        // Volume control
        HBox volumeBox = new HBox(10);
        volumeBox.setAlignment(Pos.CENTER);
        Label volumeLabel = new Label("🔊 Volume:");
        volumeSlider = new Slider(0, 1, 0.5);
        volumeSlider.setPrefWidth(200);
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            playerController.setVolume(newVal.doubleValue());
        });
        volumeBox.getChildren().addAll(volumeLabel, volumeSlider);
        
        // Status label
        statusLabel = new Label("Ready");
        statusLabel.setAlignment(Pos.CENTER);
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        
        controlBox.getChildren().addAll(
            currentTrackLabel, 
            progressBox, 
            buttonBox, 
            volumeBox, 
            statusLabel
        );
        
        return controlBox;
    }
    
    // Event handlers
    private void connectToServer() {
        statusLabel.setText("Connecting to server...");
        
        new Thread(() -> {
            boolean success = networkClient.connect();
            Platform.runLater(() -> {
                if (success) {
                    statusLabel.setText("Connected to server: " + SERVER_HOST + ":" + SERVER_PORT);
                    refreshLibrary();
                } else {
                    statusLabel.setText("Failed to connect to server");
                    showAlert("Connection Error", 
                             "Could not connect to server at " + SERVER_HOST + ":" + SERVER_PORT);
                }
            });
        }).start();
    }
    
    private void disconnectFromServer() {
        networkClient.disconnect();
        statusLabel.setText("Disconnected from server");
        libraryListView.getItems().clear();
    }
    
    private void refreshLibrary() {
        if (!networkClient.isConnected()) {
            showAlert("Not Connected", "Please connect to server first.");
            return;
        }
        
        statusLabel.setText("Loading library...");
        
        new Thread(() -> {
            List<Track> tracks = networkClient.requestTrackList();
            Platform.runLater(() -> {
                libraryListView.getItems().clear();
                libraryListView.getItems().addAll(tracks);
                statusLabel.setText("Library loaded: " + tracks.size() + " tracks");
            });
        }).start();
    }
    
    private void addSelectedToQueue() {
        Track selected = libraryListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            playerController.addToQueue(selected);
            updateQueueView();
            statusLabel.setText("Added to queue: " + selected.getFullName());
        }
    }
    
    private void addSelectedToStack() {
        Track selected = libraryListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            playerController.addToPlayNext(selected);
            updateStackView();
            statusLabel.setText("Added to Play Next: " + selected.getFullName());
        }
    }
    
    private void playSelectedTrack() {
        Track selected = libraryListView.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        
        statusLabel.setText("Downloading track...");
        
        new Thread(() -> {
            String tempPath = "temp/" + selected.getId() + ".mp3";
            File audioFile = networkClient.downloadTrack(selected.getId(), tempPath);
            
            if (audioFile != null) {
                // Update track with local file path
                selected.setFilePath(audioFile.getAbsolutePath());
                Platform.runLater(() -> {
                    playerController.playTrack(selected);
                    statusLabel.setText("Playing: " + selected.getFullName());
                });
            } else {
                Platform.runLater(() -> {
                    statusLabel.setText("Failed to download track");
                    showAlert("Download Error", "Could not download track from server");
                });
            }
        }).start();
    }
    
    private void togglePlayPause() {
        if (playerController.getState() == MusicPlayerController.PlaybackState.PLAYING) {
            playerController.pausePlayback();
        } else if (playerController.getState() == MusicPlayerController.PlaybackState.PAUSED) {
            playerController.resumePlayback();
        } else {
            playerController.playNext();
        }
    }
    
    private void removeFromQueue() {
        int selectedIndex = queueListView.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            playerController.getPlayQueue().removeByIndex(selectedIndex);
            updateQueueView();
        }
    }
    
    private void removeFromStack() {
        int selectedIndex = stackListView.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            playerController.getPlayNextStack().removeByIndex(selectedIndex);
            updateStackView();
        }
    }
    
    private void clearQueue() {
        playerController.getPlayQueue().clear();
        updateQueueView();
    }
    
    private void clearStack() {
        playerController.getPlayNextStack().clear();
        updateStackView();
    }
    
    private void updateQueueView() {
        queueListView.getItems().clear();
        queueListView.getItems().addAll(playerController.getPlayQueue().getAllTracks());
    }
    
    private void updateStackView() {
        stackListView.getItems().clear();
        stackListView.getItems().addAll(playerController.getPlayNextStack().getAllTracks());
    }
    
    // Player listeners
    private void setupPlayerListeners() {
        playerController.addListener(new MusicPlayerController.PlayerListener() {
            @Override
            public void onTrackChanged(Track track) {
                currentTrackLabel.setText("♫ " + track.getFullName());
                updateQueueView();
                updateStackView();
            }
            
            @Override
            public void onStateChanged(MusicPlayerController.PlaybackState state) {
                switch (state) {
                    case PLAYING:
                        playPauseButton.setText("⏸ Pause");
                        break;
                    case PAUSED:
                        playPauseButton.setText("▶ Resume");
                        break;
                    case STOPPED:
                        playPauseButton.setText("▶ Play");
                        currentTrackLabel.setText("No track playing");
                        progressBar.setProgress(0);
                        timeLabel.setText("0:00 / 0:00");
                        break;
                }
            }
            
            @Override
            public void onProgressUpdate(double currentTime, double totalTime) {
                progressBar.setProgress(currentTime / totalTime);
                timeLabel.setText(formatTime(currentTime) + " / " + formatTime(totalTime));
            }
            
            @Override
            public void onTrackEnded() {
                // Auto-handled by controller
            }
        });
    }
    
    // Utilities
    private String formatTime(double seconds) {
        int mins = (int) seconds / 60;
        int secs = (int) seconds % 60;
        return String.format("%d:%02d", mins, secs);
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText("Music Player v1.0");
        alert.setContentText("JavaFX Music Streaming Client\n\n" +
                            "Converted from C++ console application\n" +
                            "Features:\n" +
                            "- Client-Server architecture\n" +
                            "- Queue and Stack playlists\n" +
                            "- Audio streaming and playback");
        alert.showAndWait();
    }
    
    private void cleanup() {
        playerController.stopPlayback();
        networkClient.disconnect();
    }
    
    // Custom cell renderer
    static class TrackListCell extends ListCell<Track> {
        @Override
        protected void updateItem(Track track, boolean empty) {
            super.updateItem(track, empty);
            if (empty || track == null) {
                setText(null);
            } else {
                setText(track.getFullName() + " (" + formatDuration(track.getDuration()) + ")");
            }
        }
        
        private String formatDuration(int seconds) {
            int mins = seconds / 60;
            int secs = seconds % 60;
            return String.format("%d:%02d", mins, secs);
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
