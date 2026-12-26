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
import org.teavm.model.instructions.ConstructInstruction;
import org.teavm.model.instructions.InvokeInstruction;

/**
 * Runs inside the TeaVM compiler, for the bot page only: the one Random of EntityManager and the one of ParticlesManager
 * become a {@link web.bot.StaticRandom}. It gives the same numbers, and can be started again with a new run.
 */
public class BotCalls implements ClassHolderTransformer {
    private static final String GAME = "com.blackoutburst.pixelstarship.";

    @Override
    public void transformClass(ClassHolder cls, ClassHolderTransformerContext context) {
        if (cls.getName().equals(GAME + "Entity.EntityManager")) {
            replace(cls, "web.bot.StaticRandom$OfEntities");
        } else if (cls.getName().equals(GAME + "Particles.ParticlesManager")) {
            replace(cls, "web.bot.StaticRandom$OfParticles");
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
