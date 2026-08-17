package com.example.dragonsoath;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import static com.almasb.fxgl.dsl.FXGL.*;
import com.almasb.fxgl.entity.Entity;
import javafx.scene.input.KeyCode;
import com.almasb.fxgl.physics.CollisionHandler;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.util.Duration;
import javafx.geometry.Point2D;
public class Main extends GameApplication {
    private Entity player;
    private Entity npc;
    private boolean hasWeapon = false;
    private Entity enemy;
    private int playerHealth = 100;
    private int enemyHealth = 50;
    private long lastPlayerDamageTime = 0;
    private int currentLevel = 1;
    private java.util.List<Entity> crystals = new java.util.ArrayList<>();
    private int crystalsActivated = 0;
    private Entity lockedGate;
    private boolean eggCollected = false;
    private boolean shieldCollected = false;
    private java.util.List<Entity> forestEnemies = new java.util.ArrayList<>();
    private int enemiesDefeated = 0;
    private Entity forestGate;
    private Entity sudokuTablet;
    private boolean sudokuOpen = false;
    private boolean sudokuSolved = false;
    private int selectedRow = -1;
    private int selectedCol = -1;

    private final int[][] sudokuPuzzle = {
            {1, 0, 3, 4},
            {0, 4, 1, 0},
            {2, 1, 0, 3},
            {0, 3, 2, 1}
    };
    private final int[][] sudokuSolution = {
            {1, 2, 3, 4},
            {3, 4, 1, 2},
            {2, 1, 4, 3},
            {4, 3, 2, 1}
    };
    private final Text[][] sudokuCells = new Text[4][4];
    private final boolean[][] sudokuGivenClue = new boolean[4][4];
    private VBox sudokuRoot;
    private Entity boss;
    private int bossHealth = 130;
    private int bossMaxHealth = 130;
    private long lastBossAttackTime = 0;
    private boolean bossDefeated = false;
    private boolean gamePaused = false;
    private VBox pauseMenu;
    private boolean gameOver = false;
    private VBox gameOverScreen;
    private boolean canPlayerAct() {
        return !sudokuOpen && !gamePaused && !gameOver && !victoryScreen.isVisible();
    }
    private VBox victoryScreen;
    private Text healthLabel;
    private Rectangle healthBarBackground;
    private Rectangle healthBarFill;
    private int eggsCollected = 0;
    private Text eggLabel;
    private Text inventoryLabel;
    private void healPlayer(int amount) {
        playerHealth = Math.min(100, playerHealth + amount);
        updateHealthBar();
    }





    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1280);
        settings.setHeight(720);
        settings.setTitle("The Dragon's Oath");
        settings.setVersion("0.1");
        settings.setMainMenuEnabled(true);
        settings.setSceneFactory(new MySceneFactory());
    }
    @Override
    protected void initGame() {
        getGameScene().setBackgroundColor(Color.rgb(35, 8, 8));
        loadLevel1();
        loopBGM("got_theme.mp3");
        buildSudokuUI();

        pauseMenu = new VBox(15);
        pauseMenu.setAlignment(Pos.CENTER);
        pauseMenu.setLayoutX(getAppWidth() / 2.0 - 100);
        pauseMenu.setLayoutY(getAppHeight() / 2.0 - 80);
        pauseMenu.setPadding(new Insets(20));
        pauseMenu.setBackground(new Background(new BackgroundFill(
                Color.rgb(20, 15, 10, 0.92), new CornerRadii(10), Insets.EMPTY)));

        Text pausedTitle = new Text("PAUSED");
        pausedTitle.setFill(Color.WHITE);
        pausedTitle.setFont(Font.font(28));

        Button resumeButton = new Button("Resume");
        resumeButton.setOnAction(e -> {
            gamePaused = false;
            pauseMenu.setVisible(false);
        });

        Button quitButton = new Button("Quit to Menu");
        quitButton.setOnAction(e -> {
            getGameController().gotoMainMenu();
        });

        pauseMenu.getChildren().addAll(pausedTitle, resumeButton, quitButton);
        pauseMenu.setVisible(false);
        getGameScene().addUINode(pauseMenu);


        gameOverScreen = new VBox(15);
        gameOverScreen.setAlignment(Pos.CENTER);
        gameOverScreen.setLayoutX(getAppWidth() / 2.0 - 150);
        gameOverScreen.setLayoutY(getAppHeight() / 2.0 - 80);
        gameOverScreen.setPadding(new Insets(20));
        gameOverScreen.setBackground(new Background(new BackgroundFill(
                Color.rgb(20, 0, 0, 0.9), new CornerRadii(10), Insets.EMPTY)));

        Text gameOverTitle = new Text("GAME OVER");
        gameOverTitle.setFill(Color.rgb(220, 60, 60));
        gameOverTitle.setFont(Font.font(32));

        Text gameOverSubtitle = new Text("The Dragon Saviour has fallen...");
        gameOverSubtitle.setFill(Color.WHITE);
        gameOverSubtitle.setFont(Font.font(16));

        gameOverScreen.getChildren().addAll(gameOverTitle, gameOverSubtitle);
        gameOverScreen.setVisible(false);
        getGameScene().addUINode(gameOverScreen);


        victoryScreen = new VBox(15);
        victoryScreen.setAlignment(Pos.CENTER);
        victoryScreen.setLayoutX(getAppWidth() / 2.0 - 200);
        victoryScreen.setLayoutY(getAppHeight() / 2.0 - 100);
        victoryScreen.setPadding(new Insets(20));
        victoryScreen.setBackground(new Background(new BackgroundFill(
                Color.rgb(30, 20, 0, 0.92), new CornerRadii(10), Insets.EMPTY)));

        Text victoryTitle = new Text("THE DRAGON'S OATH");
        victoryTitle.setFill(Color.rgb(255, 210, 100));
        victoryTitle.setFont(Font.font(28));

        Text victorySubtitle1 = new Text("Peace has returned to the village.");
        victorySubtitle1.setFill(Color.WHITE);
        victorySubtitle1.setFont(Font.font(16));

        Text victorySubtitle2 = new Text("YOU WON!");
        victorySubtitle2.setFill(Color.rgb(150, 255, 150));
        victorySubtitle2.setFont(Font.font(22));

        victoryScreen.getChildren().addAll(victoryTitle, victorySubtitle1, victorySubtitle2);
        victoryScreen.setVisible(false);
        getGameScene().addUINode(victoryScreen);

        healthLabel = new Text("Health");
        healthLabel.setFill(Color.WHITE);
        healthLabel.setFont(Font.font(14));
        healthLabel.setLayoutX(20);
        healthLabel.setLayoutY(30);
        getGameScene().addUINode(healthLabel);

        healthBarBackground = new Rectangle(200, 20, Color.rgb(40, 40, 40));
        healthBarBackground.setLayoutX(20);
        healthBarBackground.setLayoutY(40);
        getGameScene().addUINode(healthBarBackground);

        healthBarFill = new Rectangle(200, 20, Color.rgb(200, 40, 40));
        healthBarFill.setLayoutX(20);
        healthBarFill.setLayoutY(40);
        getGameScene().addUINode(healthBarFill);

        eggLabel = new Text("Dragon Eggs: 0/3");
        eggLabel.setFill(Color.rgb(230, 240, 255));
        eggLabel.setFont(Font.font(14));
        eggLabel.setLayoutX(20);
        eggLabel.setLayoutY(80);
        getGameScene().addUINode(eggLabel);

        inventoryLabel = new Text("Weapon: No | Shield: No");
        inventoryLabel.setFill(Color.rgb(220, 220, 220));
        inventoryLabel.setFont(Font.font(14));
        inventoryLabel.setLayoutX(20);
        inventoryLabel.setLayoutY(105);
        getGameScene().addUINode(inventoryLabel);




        getPhysicsWorld().addCollisionHandler(new CollisionHandler(EntityType.PLAYER, EntityType.WALL) {
            @Override
            protected void onCollisionBegin(Entity player, Entity wall) {
                // Movement blocking happens automatically once both are collidable
            }
        });
        getPhysicsWorld().addCollisionHandler(new CollisionHandler(EntityType.PLAYER, EntityType.ENEMY) {
            @Override
            protected void onCollision(Entity player, Entity enemy) {
                if (sudokuOpen || gamePaused || gameOver) {
                    return;
                }

                long now = System.currentTimeMillis();

                if (now - lastPlayerDamageTime > 1000) {
                    playerHealth -= 5;
                    lastPlayerDamageTime = now;
                    updateHealthBar();
                    flashPlayerDamage();
                    System.out.println("Player hit! Health: " + playerHealth);

                    if (playerHealth <= 0) {
                        triggerGameOver();
                    }
                }
            }
        });
        getPhysicsWorld().addCollisionHandler(new CollisionHandler(EntityType.PLAYER, EntityType.PORTAL) {
            @Override
            protected void onCollisionBegin(Entity player, Entity portal) {
                if (currentLevel == 1) {
                    currentLevel = 2;
                    getGameWorld().getEntitiesCopy().forEach(e -> {
                        if (e != player) e.removeFromWorld();
                    });
                    getGameScene().setBackgroundColor(Color.rgb(20, 15, 45));
                    loadLevel2();
                    healPlayer(20);
                } else if (currentLevel == 2) {
                    currentLevel = 3;
                    getGameWorld().getEntitiesCopy().forEach(e -> {
                        if (e != player) e.removeFromWorld();
                    });
                    getGameScene().setBackgroundColor(Color.rgb(10, 25, 12));
                    loadLevel3();
                    healPlayer(20);
                } else if (currentLevel == 3) {
                    currentLevel = 4;
                    getGameWorld().getEntitiesCopy().forEach(e -> {
                        if (e != player) e.removeFromWorld();
                    });
                    getGameScene().setBackgroundColor(Color.rgb(15, 10, 15));
                    loadLevel4();
                    healPlayer(30);
                }
            }
        });
        getPhysicsWorld().addCollisionHandler(new CollisionHandler(EntityType.PLAYER, EntityType.LOCKED_GATE) {
            @Override
            protected void onCollisionBegin(Entity player, Entity gate) {
                // Blocks movement automatically since both are collidable — same as WALL
            }
        });
        getPhysicsWorld().addCollisionHandler(new CollisionHandler(EntityType.PLAYER, EntityType.EGG) {
            @Override
            protected void onCollisionBegin(Entity player, Entity egg) {
                play("coin2.wav");
                eggCollected = true;
                eggsCollected++;
                eggLabel.setText(" Dragon Egg: " + eggsCollected + "/3");
                getDialogService().showMessageBox("You found Dragon Egg #" + eggsCollected + "!");
                checkLevel2Complete();

                animationBuilder()
                        .duration(Duration.seconds(0.3))
                        .onFinished(egg::removeFromWorld)
                        .scale(egg)
                        .from(new Point2D(1, 1))
                        .to(new Point2D(1.8, 1.8))
                        .buildAndPlay();
            }
        });



        getPhysicsWorld().addCollisionHandler(new CollisionHandler(EntityType.PLAYER, EntityType.SHIELD) {
            @Override
            protected void onCollisionBegin(Entity player, Entity shield) {
                play("coin2.wav");
                shieldCollected = true;
                updateInventoryLabel();
                getDialogService().showMessageBox("You received a Shield!");
                checkLevel2Complete();

                animationBuilder()
                        .duration(Duration.seconds(0.3))
                        .onFinished(shield::removeFromWorld)
                        .scale(shield)
                        .from(new Point2D(1, 1))
                        .to(new Point2D(1.8, 1.8))

                        .buildAndPlay();
            }
        });
        getPhysicsWorld().addCollisionHandler(new CollisionHandler(EntityType.PLAYER, EntityType.BOSS) {
            @Override
            protected void onCollision(Entity player, Entity bossEntity) {
                if (bossDefeated || sudokuOpen || gamePaused || gameOver) {
                    return;
                }

                long now = System.currentTimeMillis();

                if (now - lastBossAttackTime > 1000) {
                    playerHealth -= 10;
                    lastBossAttackTime = now;
                    updateHealthBar();
                    flashPlayerDamage();
                    System.out.println("Boss hit you! Health: " + playerHealth);

                    if (playerHealth <= 0) {
                        triggerGameOver();
                    }
                }
            }
        });
    }

    private void triggerGameOver() {
        if (gameOver) {
            return;
        }
        gameOver = true;
        gameOverScreen.setVisible(true);
    }

    private void updateHealthBar() {
        double healthPercent = Math.max(0, playerHealth) / 100.0;
        healthBarFill.setWidth(200 * healthPercent);
    }

    private void updateInventoryLabel() {
        String weaponStatus = hasWeapon ? "Yes" : "No";
        String shieldStatus = shieldCollected ? "Yes" : "No";
        inventoryLabel.setText("Weapon: " + weaponStatus + " | Shield: " + shieldStatus);
    }
    private void flashPlayerDamage() {
        Rectangle playerShape = (Rectangle) player.getViewComponent().getChildren().get(0);

        animationBuilder()
                .duration(Duration.seconds(0.06))
                .repeat(6)
                .autoReverse(true)
                .animate(playerShape.fillProperty())
                .from(Color.rgb(255, 140, 30))
                .to(Color.RED)
                .buildAndPlay();
    }

    private void loadLevel1() {
        player = entityBuilder()
                .type(EntityType.PLAYER)
                .at(600, 300)
                .viewWithBBox(new Rectangle(40, 40, Color.rgb(255, 140, 30)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.WALL)
                .at(0, 0)
                .viewWithBBox(new Rectangle(getAppWidth(), 20, Color.rgb(60, 25, 20)))
                .collidable()
                .buildAndAttach();


        entityBuilder()
                .type(EntityType.WALL)
                .at(0, getAppHeight() - 20)
                .viewWithBBox(new Rectangle(getAppWidth(), 20, Color.rgb(60, 25, 20)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.WALL)
                .at(0, 0)
                .viewWithBBox(new Rectangle(20, getAppHeight(), Color.rgb(60, 25, 20)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.WALL)
                .at(getAppWidth() - 20, 0)
                .viewWithBBox(new Rectangle(20, getAppHeight(), Color.rgb(60, 25, 20)))
                .collidable()
                .buildAndAttach();

        npc = entityBuilder()
                .type(EntityType.NPC)
                .at(300, 300)
                .viewWithBBox(new Rectangle(40, 40, Color.rgb(120, 200, 255)))
                .buildAndAttach();

        enemy = entityBuilder()
                .type(EntityType.ENEMY)
                .at(900, 500)
                .viewWithBBox(new Rectangle(40, 40, Color.rgb(180, 20, 20)))
                .collidable()
                .buildAndAttach();
        entityBuilder()
                .type(EntityType.PORTAL)
                .at(1150, 300)
                .viewWithBBox(new Rectangle(40, 40, Color.rgb(150, 60, 220)))
                .collidable()
                .buildAndAttach();
    }


    private void loadLevel2() {
        crystals.clear();
        crystalsActivated = 0;

        player.setPosition(600, 600);

        entityBuilder()
                .type(EntityType.WALL)
                .at(0, 0)
                .viewWithBBox(new Rectangle(getAppWidth(), 20, Color.rgb(50, 45, 70)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.WALL)
                .at(0, getAppHeight() - 20)
                .viewWithBBox(new Rectangle(getAppWidth(), 20, Color.rgb(50, 45, 70)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.WALL)
                .at(0, 0)
                .viewWithBBox(new Rectangle(20, getAppHeight(), Color.rgb(50, 45, 70)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.WALL)
                .at(getAppWidth() - 20, 0)
                .viewWithBBox(new Rectangle(20, getAppHeight(), Color.rgb(50, 45, 70)))
                .collidable()
                .buildAndAttach();

        Entity crystal1 = entityBuilder()
                .type(EntityType.CRYSTAL)
                .at(300, 200)
                .viewWithBBox(new Rectangle(30, 30, Color.rgb(100, 220, 255)))
                .with("activated",false)
                .buildAndAttach();

        Entity crystal2 = entityBuilder()
                .type(EntityType.CRYSTAL)
                .at(600, 150)
                .viewWithBBox(new Rectangle(30, 30, Color.rgb(100, 220, 255)))
                .with("activated",false)
                .buildAndAttach();

        Entity crystal3 = entityBuilder()
                .type(EntityType.CRYSTAL)
                .at(900, 200)
                .viewWithBBox(new Rectangle(30, 30, Color.rgb(100, 220, 255)))
                .with("activated",false)
                .buildAndAttach();
        lockedGate = entityBuilder()
                .type(EntityType.LOCKED_GATE)
                .at(590, 80)
                .viewWithBBox(new Rectangle(100, 20, Color.rgb(90, 40, 100)))
                .collidable()
                .buildAndAttach();

        crystals.add(crystal1);
        crystals.add(crystal2);
        crystals.add(crystal3);
    }
    private void checkLevel2Complete() {
        if (eggCollected && shieldCollected) {
            entityBuilder()
                    .type(EntityType.PORTAL)
                    .at(600, 600)
                    .viewWithBBox(new Rectangle(40, 40, Color.rgb(150, 60, 220)))
                    .collidable()
                    .buildAndAttach();
        }
    }
    private void spawnLevel2Rewards() {
        entityBuilder()
                .type(EntityType.EGG)
                .at(560, 30)
                .viewWithBBox(new Rectangle(35, 35, Color.rgb(230, 240, 255)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.SHIELD)
                .at(650, 30)
                .viewWithBBox(new Rectangle(35, 35, Color.rgb(150, 170, 255)))
                .collidable()
                .buildAndAttach();
    }

    private void loadLevel3() {
        forestEnemies.clear();
        enemiesDefeated = 0;

        player.setPosition(600, 600);

        entityBuilder()
                .type(EntityType.WALL)
                .at(0, 0)
                .viewWithBBox(new Rectangle(getAppWidth(), 20, Color.rgb(20, 60, 25)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.WALL)
                .at(0, getAppHeight() - 20)
                .viewWithBBox(new Rectangle(getAppWidth(), 20, Color.rgb(20, 60, 25)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.WALL)
                .at(0, 0)
                .viewWithBBox(new Rectangle(20, getAppHeight(), Color.rgb(20, 60, 25)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.WALL)
                .at(getAppWidth() - 20, 0)
                .viewWithBBox(new Rectangle(20, getAppHeight(), Color.rgb(20, 60, 25)))
                .collidable()
                .buildAndAttach();

        Entity forestEnemy1 = entityBuilder()
                .type(EntityType.ENEMY)
                .at(300, 250)
                .viewWithBBox(new Rectangle(40, 40, Color.rgb(180, 20, 20)))
                .collidable()
                .with("health", 20)
                .buildAndAttach();

        Entity forestEnemy2 = entityBuilder()
                .type(EntityType.ENEMY)
                .at(600, 400)
                .viewWithBBox(new Rectangle(40, 40, Color.rgb(180, 20, 20)))
                .collidable()
                .with("health", 20)
                .buildAndAttach();

        Entity forestEnemy3 = entityBuilder()
                .type(EntityType.ENEMY)
                .at(900, 250)
                .viewWithBBox(new Rectangle(40, 40, Color.rgb(180, 20, 20)))
                .collidable()
                .with("health", 20)
                .buildAndAttach();

        forestEnemies.add(forestEnemy1);
        forestEnemies.add(forestEnemy2);
        forestEnemies.add(forestEnemy3);

        forestGate = entityBuilder()
                .type(EntityType.LOCKED_GATE)
                .at(590, 80)
                .viewWithBBox(new Rectangle(100, 20, Color.rgb(90, 40, 100)))
                .collidable()
                .buildAndAttach();

        sudokuTablet = entityBuilder()
                .type(EntityType.SUDOKU_TABLET)
                .at(150, 400)
                .viewWithBBox(new Rectangle(40, 50, Color.rgb(140, 130, 100)))
                .buildAndAttach();
    }
    private void spawnLevel3Rewards() {
        entityBuilder()
                .type(EntityType.EGG)
                .at(560, 30)
                .viewWithBBox(new Rectangle(35, 35, Color.rgb(230, 240, 255)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.PORTAL)
                .at(600, 600)
                .viewWithBBox(new Rectangle(40, 40, Color.rgb(150, 60, 220)))
                .collidable()
                .buildAndAttach();
    }

    private void buildSudokuUI() {
        sudokuRoot = new VBox(12);
        sudokuRoot.setAlignment(Pos.CENTER);
        sudokuRoot.setPadding(new Insets(20));
        sudokuRoot.setLayoutX(getAppWidth() / 2.0 - 160);
        sudokuRoot.setLayoutY(getAppHeight() / 2.0 - 220);
        sudokuRoot.setBackground(new Background(new BackgroundFill(
                Color.rgb(20, 15, 10, 0.95), new CornerRadii(10), Insets.EMPTY)));

        Text title = new Text("Solve the Ancient Sudoku");
        title.setFill(Color.rgb(230, 200, 120));
        title.setFont(Font.font(20));

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(4);
        grid.setVgap(4);

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                int row = r;
                int col = c;

                sudokuGivenClue[row][col] = sudokuPuzzle[row][col] != 0;

                Rectangle cellBg = new Rectangle(55, 55);
                cellBg.setFill(Color.rgb(40, 30, 25));
                cellBg.setStroke(Color.rgb(150, 120, 60));

                Text cellText = new Text();
                cellText.setFont(Font.font(22));

                if (sudokuGivenClue[row][col]) {
                    cellText.setText(String.valueOf(sudokuPuzzle[row][col]));
                    cellText.setFill(Color.rgb(230, 200, 120));
                } else {
                    cellText.setFill(Color.WHITE);
                }

                sudokuCells[row][col] = cellText;

                StackPane cellPane = new StackPane(cellBg, cellText);
                cellPane.setOnMouseClicked(e -> {
                    if (!sudokuGivenClue[row][col]) {
                        selectedRow = row;
                        selectedCol = col;
                    }
                });

                grid.add(cellPane, col, row);
            }
        }

        Button checkButton = new Button("Check Solution");
        checkButton.setOnAction(e -> checkSudokuSolution());

        Button closeButton = new Button("Close");
        closeButton.setOnAction(e -> closeSudoku());

        sudokuRoot.getChildren().addAll(title, grid, checkButton, closeButton);
        sudokuRoot.setVisible(false);

        getGameScene().addUINode(sudokuRoot);
    }

    private void openSudoku() {
        sudokuOpen = true;
        sudokuRoot.setVisible(true);
    }

    private void closeSudoku() {
        sudokuOpen = false;
        sudokuRoot.setVisible(false);
    }

    private void checkSudokuSolution() {
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                String text = sudokuCells[r][c].getText();
                int value = text.isEmpty() ? 0 : Integer.parseInt(text);

                if (value != sudokuSolution[r][c]) {
                    getDialogService().showMessageBox("Not quite right. Try again.");
                    return;
                }
            }
        }

        sudokuSolved = true;
        closeSudoku();
        getDialogService().showMessageBox("The ancient shrine glows... Sudoku solved!");
        checkLevel3Complete();
    }
    private void checkLevel3Complete() {
        if (enemiesDefeated >= 3 && sudokuSolved) {
            System.out.println("Forest fully cleared!");
            forestGate.removeFromWorld();
            spawnLevel3Rewards();
        }
    }

    private void loadLevel4() {
        bossHealth = 150;
        bossDefeated = false;

        player.setPosition(600, 600);

        entityBuilder()
                .type(EntityType.WALL)
                .at(0, 0)
                .viewWithBBox(new Rectangle(getAppWidth(), 20, Color.rgb(120, 40, 90)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.WALL)
                .at(0, getAppHeight() - 20)
                .viewWithBBox(new Rectangle(getAppWidth(), 20, Color.rgb(120, 40, 90)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.WALL)
                .at(0, 0)
                .viewWithBBox(new Rectangle(20, getAppHeight(), Color.rgb(120, 40, 90)))
                .collidable()
                .buildAndAttach();

        entityBuilder()
                .type(EntityType.WALL)
                .at(getAppWidth() - 20, 0)
                .viewWithBBox(new Rectangle(20, getAppHeight(), Color.rgb(120, 40, 90)))
                .collidable()
                .buildAndAttach();

        boss = entityBuilder()
                .type(EntityType.BOSS)
                .at(600, 150)
                .viewWithBBox(new Rectangle(70, 70, Color.BLACK))
                .collidable()
                .buildAndAttach();
        Rectangle bossShape = (Rectangle) boss.getViewComponent().getChildren().get(0);
        bossShape.setStroke(Color.rgb(220, 40, 40));
        bossShape.setStrokeWidth(3);
    }
    private void spawnLevel4Reward() {
        getDialogService().showMessageBox(
                "You have defeated the Black Rider!\n" +
                        "Turns out stealing three dragon eggs wasn't the greatest career choice.\n" +
                        "Egg #3 is back, all three are safe, and peace has officially been restored.\n" +
                        "Skill issue.",
                () -> {
                    victoryScreen.setVisible(true);
                }
        );
    }


    @Override
    protected void initInput() {
            double wallThickness = 20;
            double playerSize = 40;

            onKey(KeyCode.W, () -> {
                if (canPlayerAct() && player.getY() > wallThickness) {
                    player.translateY(-5);
                }
            });
            onKey(KeyCode.S, () -> {
                if (canPlayerAct() && player.getY() < getAppHeight() - wallThickness - playerSize) {
                    player.translateY(5);
                }
            });
            onKey(KeyCode.A, () -> {
                if ( canPlayerAct() && player.getX() > wallThickness) {
                    player.translateX(-5);
                }
            });
            onKey(KeyCode.D, () -> {
                if ( canPlayerAct() && player.getX() < getAppWidth() - wallThickness - playerSize) {
                    player.translateX(5);


                        }
                    });
        onKeyDown(KeyCode.E, () -> {
            if (currentLevel == 1) {
                double distance = player.getCenter().distance(npc.getCenter());

                if (distance < 120) {
                    getDialogService().showMessageBox(
                            "Humans and dragons lived peacefully for years " +
                                    "\nThen the Black Rider showed up and stole three dragon eggs for absolutely no reason. " +
                                    "\nNow you have to find them and defeat him. Because apparently nobody else can.",
                            () -> {
                                if (!hasWeapon) {
                                    hasWeapon = true;
                                    updateInventoryLabel();
                                    getDialogService().showMessageBox("You received a Sword!");
                                }
                            }
                    );
                }
            } else if (currentLevel == 2) {
                for (Entity crystal : crystals) {
                    double distance = player.getCenter().distance(crystal.getCenter());
                    boolean alreadyActivated = crystal.getBoolean("activated");

                    if (distance < 60 && !alreadyActivated) {
                        crystal.getViewComponent().clearChildren();
                        crystal.getViewComponent().addChild(new Rectangle(30, 30, Color.rgb(255, 230, 100)));
                        crystal.setProperty("activated", true);

                        crystalsActivated++;
                        System.out.println("Crystal activated! (" + crystalsActivated + "/3)");

                        if (crystalsActivated >= 3) {
                            System.out.println("Puzzle solved!");
                            lockedGate.removeFromWorld();
                            spawnLevel2Rewards();
                        }
                    }
                }


            } else if (currentLevel == 3) {
            double distance = player.getCenter().distance(sudokuTablet.getCenter());

            if (distance < 80 && !sudokuOpen && !sudokuSolved) {
                openSudoku();
            }
        }

        });

        onKeyDown(KeyCode.SPACE, () -> {
            if (!canPlayerAct()) {
                return;
            }

            if (!hasWeapon) {
                return;
            }

            // ...rest of your existing SPACE code stays unchanged below

            if (currentLevel == 1) {
                double distance = player.getCenter().distance(enemy.getCenter());

                if (distance < 80) {
                    enemyHealth -= 10;
                    play("punch.wav");
                    System.out.println("Hit enemy! Enemy health: " + enemyHealth);

                    if (enemyHealth <= 0) {
                        enemy.removeFromWorld();
                        System.out.println("Enemy defeated!");
                    }
                }
            } else if (currentLevel == 3) {
                for (Entity forestEnemy : new java.util.ArrayList<>(forestEnemies)) {
                    double distance = player.getCenter().distance(forestEnemy.getCenter());


                    if (distance < 80) {
                        int health = forestEnemy.getInt("health") - 10;
                        forestEnemy.setProperty("health", health);
                        System.out.println("Hit forest enemy! Health: " + health);

                        if (health <= 0) {
                            forestEnemy.removeFromWorld();
                            forestEnemies.remove(forestEnemy);
                            enemiesDefeated++;
                            System.out.println("Forest enemy defeated! (" + enemiesDefeated + "/3)");

                            if (enemiesDefeated >= 3) {
                                checkLevel3Complete();
                            }
                        }
                    }
                }
            }
            else if (currentLevel == 4 && !bossDefeated) {
                double distance = player.getCenter().distance(boss.getCenter());

                if (distance < 90) {
                    bossHealth -= 10;
                    System.out.println("Hit the Black Rider! Boss health: " + bossHealth);

                    if (bossHealth <= 0) {
                        bossDefeated = true;
                        boss.removeFromWorld();
                        eggsCollected++;
                        eggLabel.setText("Dragon Eggs : " + eggsCollected + "/3");
                        System.out.println("The Black Rider is defeated!");
                        spawnLevel4Reward();
                    }
                }
            }
        });

        onKeyDown(KeyCode.DIGIT1, () -> fillSudokuCell(1));
        onKeyDown(KeyCode.DIGIT2, () -> fillSudokuCell(2));
        onKeyDown(KeyCode.DIGIT3, () -> fillSudokuCell(3));
        onKeyDown(KeyCode.DIGIT4, () -> fillSudokuCell(4));
        onKeyDown(KeyCode.BACK_SPACE, () -> fillSudokuCell(0));

        onKeyDown(KeyCode.ESCAPE, () -> {
            if (sudokuOpen) {
                closeSudoku();
            } else {
                gamePaused = !gamePaused;
                pauseMenu.setVisible(gamePaused);
            }
        });




        onKey(KeyCode.UP, () -> { if (canPlayerAct()) player.translateY(-5); });
        onKey(KeyCode.DOWN, () -> { if (canPlayerAct()) player.translateY(5); });
        onKey(KeyCode.LEFT, () -> { if (canPlayerAct()) player.translateX(-5); });
        onKey(KeyCode.RIGHT, () -> { if (canPlayerAct()) player.translateX(5); });
                }

    private void fillSudokuCell(int value) {
        if (!sudokuOpen || selectedRow < 0 || selectedCol < 0) {
            return;
        }

        sudokuCells[selectedRow][selectedCol].setText(value == 0 ? "" : String.valueOf(value));
    }

                public static void main (String[]args){
                    launch(args);
                }
            }