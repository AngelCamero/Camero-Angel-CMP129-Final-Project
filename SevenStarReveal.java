import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

public class SevenStarReveal extends Application {

    private static final String AUDIO_PATH =
            Path.of("audio", "adam-smasher.wav").toAbsolutePath().toUri().toString();
    private static final String DEFAULT_QUOTE = "Who do you think I am?";
    private static final double SOUNDTRACK_CUE_SECONDS = 15.0;
    private static MediaPlayer revealSoundtrack;

    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #070913;");

        // "???" + Quote
        VBox textBox = new VBox(20);
        textBox.setAlignment(Pos.CENTER);

        Text mysteryText = new Text();
        mysteryText.setFont(Font.font("Consolas", FontWeight.BOLD, 96));
        mysteryText.setFill(Color.WHITE);
        mysteryText.setScaleX(0.85);
        mysteryText.setScaleY(0.85);

        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#8B5CF6"));
        glow.setRadius(35);
        glow.setSpread(0.4);
        mysteryText.setEffect(glow);

        Text quoteText = new Text();
        quoteText.setFont(Font.font("Georgia", FontWeight.NORMAL, 22));
        quoteText.setFill(Color.web("#A855F7"));
        quoteText.setTextAlignment(TextAlignment.CENTER);
        quoteText.setWrappingWidth(600);

        Text quoteQuestionMark = new Text("?");
        quoteQuestionMark.setFont(Font.font("Georgia", FontWeight.NORMAL, 22));
        quoteQuestionMark.setFill(Color.WHITE);
        quoteQuestionMark.setOpacity(0.0);
        TextFlow quoteFlow = new TextFlow(quoteText, quoteQuestionMark);
        quoteFlow.setTextAlignment(TextAlignment.CENTER);

        textBox.getChildren().addAll(mysteryText, quoteFlow);

        // Layer 3: Test trigger button
        Button pullButton = new Button("Simulate 7★ Pull");
        pullButton.setStyle(
            "-fx-background-color: #1E293B; -fx-text-fill: white; " +
            "-fx-font-size: 16px; -fx-padding: 10 24; -fx-background-radius: 6;"
        );
        StackPane.setAlignment(pullButton, Pos.BOTTOM_CENTER);
        StackPane.setMargin(pullButton, new Insets(0, 0, 40, 0));

        pullButton.setOnAction(e -> {
            pullButton.setVisible(false);
            playSevenStarReveal(mysteryText, quoteText, quoteQuestionMark, () -> {
                pullButton.setVisible(true);
            });
        });

        root.getChildren().addAll(textBox, pullButton);

        Scene scene = new Scene(root, 900, 750);
        stage.setTitle("7-Star Reveal Animation");
        stage.setScene(scene);
        stage.show();
    }

    public void playSevenStarReveal(
            Text mysteryText, Text quoteText, Text quoteQuestionMark,
            Runnable onFinishedCallback) {
        playRevealAnimation(mysteryText, quoteText, quoteQuestionMark,
                DEFAULT_QUOTE, 250, 70, () -> {
                    PauseTransition resetDelay =
                            new PauseTransition(Duration.seconds(5));
                    resetDelay.setOnFinished(event -> {
                        resetRevealSoundtrack();
                        if (onFinishedCallback != null) {
                            onFinishedCallback.run();
                        }
                    });
                    resetDelay.play();
                });
    }

    public static void playRevealAnimation(
            Text mysteryText, Text quoteText, Text quoteQuestionMark,
            String quote, double mysteryTypingSpeed, double quoteTypingSpeed,
            Runnable onFinishedCallback) {
        playRevealAnimation(
                mysteryText, quoteText, quoteQuestionMark, quote,
                mysteryTypingSpeed, quoteTypingSpeed,
                Duration.ZERO, Duration.seconds(2.5),
                onFinishedCallback);
    }

    public static void playRevealAnimation(
            Text mysteryText, Text quoteText, Text quoteQuestionMark,
            String quote, double mysteryTypingSpeed, double quoteTypingSpeed,
            Duration openingPause, Duration mysteryScaleDuration,
            Runnable onFinishedCallback) {
        mysteryText.setVisible(true);
        mysteryText.setOpacity(1.0);
        mysteryText.setScaleX(0.85);
        mysteryText.setScaleY(0.85);
        mysteryText.setText("");
        quoteText.setText("");
        quoteText.setOpacity(1.0);
        boolean hasQuestionMark = quote.endsWith("?");
        String quoteBody = hasQuestionMark
                ? quote.substring(0, quote.length() - 1)
                : quote;
        quoteQuestionMark.setText(hasQuestionMark ? "?" : "");
        quoteQuestionMark.setOpacity(0.0);

        PauseTransition initialDarkness = new PauseTransition(openingPause);

        Timeline typeMystery = typeText(mysteryText, "???", mysteryTypingSpeed);
        ScaleTransition scaleMystery = new ScaleTransition(mysteryScaleDuration, mysteryText);
        scaleMystery.setFromX(0.85);
        scaleMystery.setFromY(0.85);
        scaleMystery.setToX(1.0);
        scaleMystery.setToY(1.0);
        scaleMystery.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition mysteryReveal = new ParallelTransition(typeMystery, scaleMystery);

        Timeline typeQuote = typeText(quoteText, quoteBody, quoteTypingSpeed);
        typeQuote.setOnFinished(event -> quoteQuestionMark.setOpacity(1.0));

        PauseTransition quoteHold = new PauseTransition(Duration.millis(500));
        SequentialTransition fullSequence = new SequentialTransition(
                initialDarkness,
                new ParallelTransition(mysteryReveal, typeQuote),
                quoteHold);

        fullSequence.setOnFinished(event -> {
            if (onFinishedCallback != null) {
                onFinishedCallback.run();
            }
        });

        double soundtrackStartSeconds = Math.max(
                0, SOUNDTRACK_CUE_SECONDS - fullSequence.getTotalDuration().toSeconds());
        playRevealSoundtrackAt(
                Duration.seconds(soundtrackStartSeconds), fullSequence::play);
    }

    private static Timeline typeText(Text target, String text, double millisPerCharacter) {
        Timeline timeline = new Timeline();
        for (int i = 1; i <= text.length(); i++) {
            int visibleCharacters = i;
            timeline.getKeyFrames().add(new KeyFrame(
                    Duration.millis(millisPerCharacter * i),
                    event -> target.setText(text.substring(0, visibleCharacters))));
        }
        return timeline;
    }

    private static void playRevealSoundtrackAt(
            Duration startPosition, Runnable onPlaybackStarted) {
        disposeRevealSoundtrack();
        MediaPlayer player = new MediaPlayer(new Media(AUDIO_PATH));
        player.setVolume(0.8);
        revealSoundtrack = player;
        AtomicBoolean started = new AtomicBoolean();
        Runnable startAnimation = () -> {
            if (started.compareAndSet(false, true)) {
                onPlaybackStarted.run();
            }
        };
        player.setOnError(() -> {
            System.err.println("Could not play 7-star soundtrack: " + player.getError());
            startAnimation.run();
        });
        player.setOnReady(() -> {
            player.seek(startPosition);
            player.setOnPlaying(startAnimation);
            player.play();
        });
    }

    public static void resetRevealSoundtrack() {
        disposeRevealSoundtrack();
    }

    public static void disposeRevealSoundtrack() {
        if (revealSoundtrack != null) {
            revealSoundtrack.setOnReady(null);
            revealSoundtrack.setOnError(null);
            revealSoundtrack.stop();
            revealSoundtrack.dispose();
            revealSoundtrack = null;
        }
    }

    @Override
    public void stop() {
        disposeRevealSoundtrack();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
