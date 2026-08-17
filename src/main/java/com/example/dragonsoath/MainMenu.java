package com.example.dragonsoath;

import com.almasb.fxgl.app.scene.FXGLMenu;
import com.almasb.fxgl.app.scene.MenuType;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.geometry.Pos;

import static com.almasb.fxgl.dsl.FXGL.*;

public class MainMenu extends FXGLMenu {

    public MainMenu() {
        super(MenuType.MAIN_MENU);
        LinearGradient stoneGradient = new LinearGradient(
                0, 0, 0, 1, true, null,
                new Stop(0, Color.rgb(45, 40, 35)),
                new Stop(1, Color.rgb(20, 18, 16))
        );

        Rectangle background = new Rectangle(getAppWidth(), getAppHeight());
        background.setFill(stoneGradient);
        getContentRoot().getChildren().add(background);

        Text title = new Text("THE DRAGON'S OATH");
        title.setFill(Color.rgb(200, 150, 80));
        title.setFont(Font.font("Serif", FontWeight.BOLD, 44));

        Text subtitle = new Text("AN ANCIENT OATH. A FALLEN KINGDOM. A DESTINY WRITTEN IN FIRE.");
        subtitle.setFill(Color.rgb(150, 140, 120));
        subtitle.setFont(Font.font("Serif", 16));

        Button playButton = new Button("Play");
        styleStoneButton(playButton);
        playButton.setOnAction(e -> fireNewGame());

        Button exitButton = new Button("Exit");
        styleStoneButton(exitButton);
        exitButton.setOnAction(e -> fireExit());

        VBox layout = new VBox(18, title, subtitle, playButton, exitButton);
        layout.setAlignment(Pos.CENTER);
        layout.setTranslateX(getAppWidth() / 2.0 - 250);
        layout.setTranslateY(getAppHeight() / 2.0 - 140);

        getContentRoot().getChildren().add(layout);
    }

    private void styleStoneButton(Button button) {
        button.setPrefWidth(160);
        button.setPrefHeight(40);
        button.setFont(Font.font("Serif", 16));
        button.setStyle(
                "-fx-background-color: rgb(60,52,45);" +
                        "-fx-text-fill: rgb(210,180,120);" +
                        "-fx-border-color: rgb(150,110,60);" +
                        "-fx-border-width: 2;" +
                        "-fx-background-radius: 4;" +
                        "-fx-border-radius: 4;"
        );
    }
}




