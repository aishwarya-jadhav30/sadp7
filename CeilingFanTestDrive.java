// Receiver: CeilingFan with multiple speed levels
class CeilingFan {
    public static final int HIGH = 3;
    public static final int MEDIUM = 2;
    public static final int LOW = 1;
    public static final int OFF = 0;

    private final String location;
    private int speed;

    public CeilingFan(String location) {
        this.location = location;
        this.speed = OFF;
    }

    public void high() {
        speed = HIGH;
        System.out.println(location + " ceiling fan is on HIGH");
    }

    public void medium() {
        speed = MEDIUM;
        System.out.println(location + " ceiling fan is on MEDIUM");
    }

    public void low() {
        speed = LOW;
        System.out.println(location + " ceiling fan is on LOW");
    }

    public void off() {
        speed = OFF;
        System.out.println(location + " ceiling fan is OFF");
    }

    public int getSpeed() {
        return speed;
    }
}

// Shared base class for CeilingFan commands to avoid duplicating undo logic
abstract class CeilingFanCommand implements Command {
    protected final CeilingFan ceilingFan;
    protected int prevSpeed;

    public CeilingFanCommand(CeilingFan ceilingFan) {
        this.ceilingFan = ceilingFan;
    }

    @Override
    public void undo() {
        switch (prevSpeed) {
            case CeilingFan.HIGH -> ceilingFan.high();
            case CeilingFan.MEDIUM -> ceilingFan.medium();
            case CeilingFan.LOW -> ceilingFan.low();
            default -> ceilingFan.off();
        }
    }
}

// Concrete Command
class CeilingFanHighCommand extends CeilingFanCommand {
    public CeilingFanHighCommand(CeilingFan ceilingFan) {
        super(ceilingFan);
    }

    @Override
    public void execute() {
        prevSpeed = ceilingFan.getSpeed();
        ceilingFan.high();
    }
}

// Concrete Command
class CeilingFanMediumCommand extends CeilingFanCommand {
    public CeilingFanMediumCommand(CeilingFan ceilingFan) {
        super(ceilingFan);
    }

    @Override
    public void execute() {
        prevSpeed = ceilingFan.getSpeed();
        ceilingFan.medium();
    }
}

// Concrete Command
class CeilingFanOffCommand extends CeilingFanCommand {
    public CeilingFanOffCommand(CeilingFan ceilingFan) {
        super(ceilingFan);
    }

    @Override
    public void execute() {
        prevSpeed = ceilingFan.getSpeed();
        ceilingFan.off();
    }
}

// Command interface supporting execute and undo
interface Command {
    void execute();
    void undo();
}

// Null Object Command
class NoCommand implements Command {
    @Override
    public void execute() {
    }

    @Override
    public void undo() {
    }
}

// Invoker supporting undo for the last executed command
class RemoteControlWithUndo {
    private final Command[] onCommands;
    private final Command[] offCommands;
    private Command undoCommand;

    public RemoteControlWithUndo() {
        onCommands = new Command[3];
        offCommands = new Command[3];
        Command noCommand = new NoCommand();
        for (int i = 0; i < 3; i++) {
            onCommands[i] = noCommand;
            offCommands[i] = noCommand;
        }
        undoCommand = noCommand;
    }

    public void setCommand(int slot, Command onCommand, Command offCommand) {
        onCommands[slot] = onCommand;
        offCommands[slot] = offCommand;
    }

    public void onButtonWasPushed(int slot) {
        onCommands[slot].execute();
        undoCommand = onCommands[slot];
    }

    public void offButtonWasPushed(int slot) {
        offCommands[slot].execute();
        undoCommand = offCommands[slot];
    }

    public void undoButtonWasPushed() {
        System.out.print("[UNDO] ");
        undoCommand.undo();
    }
}

// Client / Demo class testing Ceiling Fan Undo Command
public class CeilingFanTestDrive {
    public static void main(String[] args) {
        RemoteControlWithUndo remote = new RemoteControlWithUndo();
        CeilingFan livingRoomFan = new CeilingFan("Living Room");

        CeilingFanMediumCommand fanMedium = new CeilingFanMediumCommand(livingRoomFan);
        CeilingFanHighCommand fanHigh = new CeilingFanHighCommand(livingRoomFan);
        CeilingFanOffCommand fanOff = new CeilingFanOffCommand(livingRoomFan);

        remote.setCommand(0, fanMedium, fanOff);
        remote.setCommand(1, fanHigh, fanOff);

        System.out.println("=== Testing Ceiling Fan Undo Command ===");
        remote.onButtonWasPushed(0);   // Medium
        remote.offButtonWasPushed(0);  // Off
        remote.undoButtonWasPushed();  // Undo -> Medium

        remote.onButtonWasPushed(1);   // High
        remote.undoButtonWasPushed();  // Undo -> Medium
    }
}
