import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
public class SceneInput {
    static Robot robot;
    static void key(int key) { robot.keyPress(key); robot.delay(65); robot.keyRelease(key); }
    static void chat(String cmd) throws Exception {
        key(KeyEvent.VK_T);
        robot.delay(380);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(cmd), null);
        robot.keyPress(KeyEvent.VK_CONTROL);
        key(KeyEvent.VK_V); robot.keyRelease(KeyEvent.VK_CONTROL);
        robot.delay(210); key(KeyEvent.VK_ENTER); robot.delay(540);
    }
    public static void main(String[] args) throws Exception {
        robot = new Robot();
        if (args[0].equals("setup")) {
            chat("/tp @s 0.5 -60 0.5 0 0");
            chat("/item replace entity @s weapon.mainhand with minecraft:iron_sword");
            chat("/summon minecraft:husk 0.5 -60 2.6 {NoAI:1b,PersistenceRequired:1b}");
            key(KeyEvent.VK_R); robot.delay(500); key(KeyEvent.VK_F5);
        } else if(args[0].equals("chat")) { chat(args[1]); }
        else {
            // Record the third-person stance and actual left-click combo, then move to the side.
            robot.delay(800);
            for(int i=0;i<3;i++){
                robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);robot.delay(90);robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
                robot.delay(420);
            }
            robot.delay(500);
            robot.keyPress(KeyEvent.VK_D);robot.delay(460);robot.keyRelease(KeyEvent.VK_D);
        }
    }
}
