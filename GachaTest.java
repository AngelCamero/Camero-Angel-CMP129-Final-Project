import javafx.application.Application;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import javafx.scene.control.Label;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.Media;
import javafx.util.Duration;
import java.nio.file.Path;

public class GachaTest extends Application {
    private static final String MUSIC_URL =
            Path.of("audio", "background-loop.wav").toAbsolutePath().toUri().toString();
    private MediaPlayer backgroundMusic;
    private PauseTransition soundtrackResetDelay;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Gacha Simulator");
        Media music = new Media(MUSIC_URL);
        backgroundMusic = new MediaPlayer(music);
        backgroundMusic.setCycleCount(MediaPlayer.INDEFINITE);
        backgroundMusic.setVolume(0.25);
        backgroundMusic.setOnError(() ->
                System.err.println("Could not play background music: "
                        + backgroundMusic.getError()));
        backgroundMusic.play();

        // Create a VBox to hold the buttons and text field
        VBox vbox = new VBox(10);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(20));

        // Create a TextArea to display the result
        TextArea resultField = new TextArea();
        resultField.setEditable(false);
        resultField.setPrefWidth(450);
        resultField.setPrefHeight(300);

        TextArea historyArea = new TextArea();
        historyArea.setEditable(false);
        historyArea.setPromptText("Pull history will appear here");
        historyArea.setPrefWidth(450);
        historyArea.setPrefHeight(150);

        // Create buttons for different gacha pulls
        Button singlePullButton = new Button("Single Pull");
        Button tenPullButton = new Button("10 Pulls");
        
        // Button to view pull history
        Button historyButton = new Button("Pull History");

        // Create a label to display the pity count
        Label pityLabel = new Label(formatPityCounts());

        Text revealTitle = new Text();
        revealTitle.setFont(Font.font("Consolas", FontWeight.BOLD, 68));
        revealTitle.setFill(Color.WHITE);
        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#8B5CF6"));
        glow.setRadius(30);
        glow.setSpread(0.4);
        revealTitle.setEffect(glow);

        Text revealQuote = new Text();
        revealQuote.setFont(Font.font("Georgia", FontWeight.NORMAL, 22));
        revealQuote.setFill(Color.web("#A855F7"));
        revealQuote.setTextAlignment(TextAlignment.CENTER);
        revealQuote.setWrappingWidth(440);
        Text quoteQuestionMark = new Text("?");
        quoteQuestionMark.setFont(Font.font("Georgia", FontWeight.NORMAL, 22));
        quoteQuestionMark.setFill(Color.WHITE);
        quoteQuestionMark.setOpacity(0);
        TextFlow quoteFlow = new TextFlow(revealQuote, quoteQuestionMark);
        quoteFlow.setTextAlignment(TextAlignment.CENTER);
        VBox revealContent = new VBox(18, revealTitle, quoteFlow);
        revealContent.setAlignment(Pos.CENTER);

        StackPane revealOverlay = new StackPane(revealContent);
        revealOverlay.setStyle("-fx-background-color: rgba(4, 6, 18, 0.96);");
        revealOverlay.setPickOnBounds(true);
        revealOverlay.setVisible(false);

        // Add event handlers for the buttons
        singlePullButton.setOnAction(e -> {
            String result = GachaPulls.singlePull();
            resultField.setText(result);
            pityLabel.setText(formatPityCounts());
            showSevenStarReveal(result, revealOverlay, revealTitle, revealQuote,
                    quoteQuestionMark, glow, singlePullButton, tenPullButton, historyButton);
        });

        tenPullButton.setOnAction(e -> {
            String result = GachaPulls.tenPulls();
            resultField.setText(result);
            // Update the pity count label after 10 pulls
            pityLabel.setText(formatPityCounts());
            showSevenStarReveal(result, revealOverlay, revealTitle, revealQuote,
                    quoteQuestionMark, glow, singlePullButton, tenPullButton, historyButton);
        });

        historyButton.setOnAction(e -> {
            historyArea.setText(PullTracker.getHistory());
        });

        // Add the controls and both result areas to the VBox
        vbox.getChildren().addAll(
                singlePullButton, tenPullButton, historyButton,
                resultField, pityLabel, historyArea);

        // Create a scene and set it on the stage
        StackPane root = new StackPane(vbox, revealOverlay);
        Scene scene = new Scene(root, 500, 650);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        if (soundtrackResetDelay != null) {
            soundtrackResetDelay.stop();
            soundtrackResetDelay = null;
        }
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.dispose();
        }
        SevenStarReveal.disposeRevealSoundtrack();
    }

    public static void main(String[] args) {
        launch(args);
    }

    private void showSevenStarReveal(
            String results,
            StackPane overlay,
            Text revealTitle,
            Text revealQuote,
            Text quoteQuestionMark,
            DropShadow glow,
            Button singlePullButton,
            Button tenPullButton,
            Button historyButton) {
        results.lines()
                .filter(item -> item.contains("(7★)"))
                .findFirst()
                .ifPresent(item -> {
                    String quote;
                    Color glowColor;
                    Color quoteColor;
                    double mysteryTypingSpeed;
                    double quoteTypingSpeed;
                    Duration openingPause = Duration.ZERO;
                    Duration mysteryScaleDuration = Duration.seconds(2.5);

                    if (item.contains("Unbound Champion")) {
                        quote = "Ive never heard of a limit that stops me";
                        glowColor = Color.web("#F97316");
                        quoteColor = Color.web("#FDBA74");
                        mysteryTypingSpeed = 140;
                        quoteTypingSpeed = 45;
                    } else if (item.contains("Cosmic guardian")) {
                        quote = "This is my domain, You just live in it";
                        glowColor = Color.web("#06B6D4");
                        quoteColor = Color.web("#67E8F9");
                        mysteryTypingSpeed = 350;
                        quoteTypingSpeed = 70;
                        mysteryScaleDuration = Duration.seconds(1.2);
                    } else {
                        quote = "Who do you think I am?";
                        glowColor = Color.web("#8B5CF6");
                        quoteColor = Color.web("#A855F7");
                        mysteryTypingSpeed = 250;
                        quoteTypingSpeed = 70;
                        mysteryScaleDuration = Duration.seconds(1.2);
                    }

                    glow.setColor(glowColor);
                    revealQuote.setFill(quoteColor);
                    singlePullButton.setDisable(true);
                    tenPullButton.setDisable(true);
                    historyButton.setDisable(true);

                    if (backgroundMusic != null) {
                        backgroundMusic.pause();
                    }
                    overlay.setOpacity(1);
                    overlay.setVisible(true);

                    SevenStarReveal.playRevealAnimation(
                            revealTitle, revealQuote, quoteQuestionMark,
                            quote, mysteryTypingSpeed, quoteTypingSpeed,
                            openingPause, mysteryScaleDuration, () -> {
                        overlay.setVisible(false);
                        overlay.setOpacity(1);
                        soundtrackResetDelay =
                                new PauseTransition(Duration.seconds(5));
                        soundtrackResetDelay.setOnFinished(event -> {
                            soundtrackResetDelay = null;
                            SevenStarReveal.resetRevealSoundtrack();
                            if (backgroundMusic != null) {
                                backgroundMusic.play();
                            }
                            singlePullButton.setDisable(false);
                            tenPullButton.setDisable(false);
                            historyButton.setDisable(false);
                        });
                        soundtrackResetDelay.play();
                    });
                });
    }

    private static String formatPityCounts() {
        return DisplayPityCount.format(
                GachaPulls.getPityCount(),
                GachaPulls.getSevenStarPityCount());
    }
}
