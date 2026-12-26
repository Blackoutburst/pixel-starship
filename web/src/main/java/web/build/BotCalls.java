package web.build;

import org.teavm.model.BasicBlock;
import org.teavm.model.ClassHolder;
import org.teavm.model.ClassHolderTransformer;
import org.teavm.model.ClassHolderTransformerContext;
import org.teavm.model.Instruction;
import org.teavm.model.MethodDescriptor;
import org.teavm.model.MethodHolder;
import org.teavm.model.MethodReference;
import org.teavm.model.ValueType;
import org.teavm.model.Variable;
import org.teavm.model.instructions.ConstructInstruction;
import org.teavm.model.instructions.InvocationType;
import org.teavm.model.instructions.InvokeInstruction;

/**
 * Runs inside the TeaVM compiler, for the bot page only: the one Random of EntityManager and the one of ParticlesManager
 * become a {@link web.bot.StaticRandom}. It gives the same numbers, and can be started again with a new run.
 * Two more calls are redirected for speed only, the runs stay the same: {@link web.BotRender} and
 * {@link com.blackoutburst.pixelstarship.Entity.ShotsNear}.
 */
public class BotCalls implements ClassHolderTransformer {
    private static final String GAME = "com.blackoutburst.pixelstarship.";

    @Override
    public void transformClass(ClassHolder cls, ClassHolderTransformerContext context) {
        if (cls.getName().equals(GAME + "Entity.EntityManager")) {
            replace(cls, "web.bot.StaticRandom$OfEntities");
        } else if (cls.getName().equals(GAME + "Particles.ParticlesManager")) {
            replace(cls, "web.bot.StaticRandom$OfParticles");
        } else if (cls.getName().matches("com\\.blackoutburst\\.pixelstarship\\.Entity\\.EntityBot[1-4]")) {
            onlyShotsNear(cls);
        }
        if (cls.getName().startsWith(GAME)) {
            onlySeenPictures(cls);
        }
    }

    /** The first loop of update() goes through the player's shots. */
    private static void onlyShotsNear(ClassHolder cls) {
        MethodHolder update = cls.getMethod(new MethodDescriptor("update", ValueType.VOID));
        int replaced = 0;
        for (BasicBlock block : update.getProgram().getBasicBlocks()) {
            for (Instruction instruction : block) {
                if (instruction instanceof InvokeInstruction
                        && ((InvokeInstruction) instruction).getMethod().getName().equals("iterator")) {
                    InvokeInstruction call = (InvokeInstruction) instruction;
                    Variable shots = call.getInstance();
                    call.setInstance(null);
                    call.setType(InvocationType.SPECIAL);
                    call.setMethod(new MethodReference(GAME + "Entity.ShotsNear", "iterator", ValueType.parse("Ljava/util/List;"),
                            ValueType.object(GAME + "Entity.Entity"), ValueType.parse("Ljava/util/Iterator;")));
                    call.setArguments(shots, update.getProgram().variableAt(0)); // 0 is "this"
                    replaced++;
                }
            }
        }
        if (replaced != 1) {
            throw new IllegalStateException(cls.getName() + " does not have exactly one loop through the shots");
        }
    }

    private static void onlySeenPictures(ClassHolder cls) {
        for (MethodHolder method : cls.getMethods()) {
            if (method.getProgram() == null) {
                continue;
            }
            for (BasicBlock block : method.getProgram().getBasicBlocks()) {
                for (Instruction instruction : block) {
                    if (instruction instanceof InvokeInstruction) {
                        InvokeInstruction call = (InvokeInstruction) instruction;
                        MethodReference called = call.getMethod();
                        if (called.getClassName().equals(GAME + "Graphics.Render") && called.getName().equals("quadS")) {
                            call.setMethod(new MethodReference("web.BotRender", called.getDescriptor()));
                        }
                    }
                }
            }
        }
    }

    private static void replace(ClassHolder cls, String type) {
        MethodHolder method = cls.getMethod(new MethodDescriptor("<clinit>", ValueType.VOID));
        int replaced = 0;
        for (BasicBlock block : method.getProgram().getBasicBlocks()) {
            for (Instruction instruction : block) {
                if (instruction instanceof ConstructInstruction) {
                    ConstructInstruction construct = (ConstructInstruction) instruction;
                    if (construct.getType().equals("java.util.Random")) {
                        construct.setType(type);
                        replaced++;
                    }
                } else if (instruction instanceof InvokeInstruction) {
                    InvokeInstruction call = (InvokeInstruction) instruction;
                    if (call.getMethod().getClassName().equals("java.util.Random")) {
                        call.setMethod(new MethodReference(type, call.getMethod().getDescriptor()));
                        replaced++;
                    }
                }
            }
        }
        if (replaced != 2) {
            throw new IllegalStateException(cls.getName() + " does not have exactly one static Random");
        }
    }
}
