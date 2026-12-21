package ee.taltech.iti0301.game.quests.chain;

import ee.taltech.iti0301.game.Core;
import ee.taltech.iti0301.game.dialogue_system.DialogueRenderer;
import ee.taltech.iti0301.game.quests.Quest;
import ee.taltech.iti0301.game.quests.QuestManager;

public class PrincessQuestChainManager {

    private int stage = 0;
    private final QuestManager questManager;
    private final DialogueRenderer dialogueRenderer;
    private final Core game;

    private boolean shouldSwitchToFinal = false;

    public PrincessQuestChainManager(Core game, QuestManager questManager, DialogueRenderer dialogueRenderer) {
        this.game = game;
        this.questManager = questManager;
        this.dialogueRenderer = dialogueRenderer;

        questManager.addQuest(new Quest(
                "talk_to_princess",
                "Talk to the Princess",
                "Talk to the princess in the castle.",
                Quest.Type.TALK_TO_THE_WOMAN,
                1,
                "She might know more about the danger.",
                Quest.QuestState.MAIN
        ));
    }

    public void interact() {
        switch (stage) {
            case 0:
                questManager.updateProgress("talk_to_princess", 1);
                dialogueRenderer.setDialogue("Princess", new String[]{
                        "Welcome, hero. These lands are cursed.",
                        "Prove your strength. Slay a small dragon to the northeast."
                });
                dialogueRenderer.show();

                questManager.addQuest(new Quest(
                        "KillSmallDragon",
                        "First Trial",
                        "Slay a small dragon.",
                        Quest.Type.KILL,
                        1,
                        "Find and kill a small dragon northeast of the castle.",
                        Quest.QuestState.OPTIONAL
                ));

                stage = 1;
                break;

            case 1:
                dialogueRenderer.setDialogue("Princess", new String[]{
                        "You must slay the small dragon first."
                });
                dialogueRenderer.show();
                break;

            case 2:
                questManager.updateProgress("return_to_princess_after_small", 1);
                dialogueRenderer.setDialogue("Princess", new String[]{
                        "Now defeat the big dragon."
                });
                dialogueRenderer.show();

                questManager.addQuest(new Quest(
                        "KillBigDragon",
                        "The Big Threat",
                        "Defeat the big dragon.",
                        Quest.Type.KILL,
                        1,
                        "Slay the big dragon, they live near to the borders.",
                        Quest.QuestState.OPTIONAL
                ));

                stage = 3;
                break;

            case 3:
                dialogueRenderer.setDialogue("Princess", new String[]{
                        "The big dragon still lives. Defeat it!"
                });
                dialogueRenderer.show();
                break;

            case 4:
                questManager.updateProgress("return_to_princess_after_big", 1);
                dialogueRenderer.setDialogue("Princess", new String[]{
                        "You’ve done everything I asked. Now defeat the final boss!"
                });
                dialogueRenderer.show();

                questManager.addQuest(new Quest(
                        "KillFinalBoss",
                        "Final Battle",
                        "Defeat the final boss in the castle.",
                        Quest.Type.BOSS_FIGHT,
                        1,
                        "The fate of the kingdom rests on you.",
                        Quest.QuestState.OPTIONAL
                ));

                stage = 5;
                break;

            case 5:
                if (questManager.isCompleted("KillFinalBoss")) {
                    dialogueRenderer.setDialogue("Princess", new String[]{
                            "You saved us all. Our kingdom is free again!"
                    });
                    dialogueRenderer.show();
                    stage = 6;
                } else {
                    dialogueRenderer.setDialogue("Princess", new String[]{
                            "The final boss still threatens our land. Go!"
                    });
                    dialogueRenderer.show();
                }
                break;

            case 6:
                if (questManager.hasActiveQuest("return_to_princess_after_final")) {
                    questManager.updateProgress("return_to_princess_after_final", 1);
                    dialogueRenderer.setDialogue("Princess", new String[]{
                            "You’ve done everything I asked.",
                            "Your journey is over now..."
                    });
                    dialogueRenderer.show();

                    shouldSwitchToFinal = true;
                    stage = 7;
                } else {
                    dialogueRenderer.setDialogue("Princess", new String[]{
                            "The final threat must be gone before peace returns."
                    });
                    dialogueRenderer.show();
                }
                break;

            default:
                dialogueRenderer.setDialogue("Princess", new String[]{
                        "Thank you, hero. You’ve done everything."
                });
                dialogueRenderer.show();
                break;
        }
    }

    public void onQuestCompleted(String questId) {
        switch (questId) {
            case "KillSmallDragon":
                if (!questManager.hasActiveQuest("return_to_princess_after_small")) {
                    questManager.addQuest(new Quest(
                            "return_to_princess_after_small",
                            "Return to the Princess",
                            "Return to the princess after slaying the small dragon.",
                            Quest.Type.TALK_TO_THE_WOMAN,
                            1,
                            "She waits for you at the castle.",
                            Quest.QuestState.MAIN
                    ));
                    stage = 2;
                }
                break;

            case "KillBigDragon":
                if (!questManager.hasActiveQuest("return_to_princess_after_big")) {
                    questManager.addQuest(new Quest(
                            "return_to_princess_after_big",
                            "Return after Big Dragon",
                            "Return to the princess after slaying the big dragon.",
                            Quest.Type.TALK_TO_THE_WOMAN,
                            1,
                            "Return to the princess to receive your final mission.",
                            Quest.QuestState.MAIN
                    ));
                    stage = 4;
                }
                break;

            case "KillFinalBoss":
                if (!questManager.hasActiveQuest("return_to_princess_after_final")) {
                    questManager.addQuest(new Quest(
                            "return_to_princess_after_final",
                            "Return to the Princess",
                            "Return to the princess after defeating the final boss.",
                            Quest.Type.TALK_TO_THE_WOMAN,
                            1,
                            "Return to the princess one last time.",
                            Quest.QuestState.MAIN
                    ));
                    stage = 6;
                }
                break;
        }
    }

    public int getStage() {
        return stage;
    }

    public boolean shouldSwitchToFinalScreen() {
        return shouldSwitchToFinal;
    }

    public void resetFinalFlag() {
        this.shouldSwitchToFinal = false;
    }

    public void setStage(int stage) {
        this.stage = stage;
    }
}
