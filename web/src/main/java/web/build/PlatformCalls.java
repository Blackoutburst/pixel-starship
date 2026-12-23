package web.build;

import org.teavm.model.BasicBlock;
import org.teavm.model.ClassHolder;
import org.teavm.model.ClassHolderTransformer;
import org.teavm.model.ClassHolderTransformerContext;
import org.teavm.model.Instruction;
import org.teavm.model.MethodHolder;
import org.teavm.model.MethodReference;
import org.teavm.model.instructions.InvokeInstruction;

/**
 * Runs inside the TeaVM compiler. The recovered code calls two methods of java.lang.System that mean something else in
 * a browser. They are sent to web.WebSystem, so the recovered files can stay as they are.
 */
public class PlatformCalls implements ClassHolderTransformer {
    @Override
    public void transformClass(ClassHolder cls, ClassHolderTransformerContext context) {
        if (!cls.getName().startsWith("com.blackoutburst.pixelstarship.")) {
            return;
        }
        for (MethodHolder method : cls.getMethods()) {
            if (method.getProgram() == null) {
                continue;
            }
            for (BasicBlock block : method.getProgram().getBasicBlocks()) {
                for (Instruction instruction : block) {
                    if (instruction instanceof InvokeInstruction) {
                        redirect((InvokeInstruction) instruction);
                    }
                }
            }
        }
    }

    private static void redirect(InvokeInstruction call) {
        MethodReference method = call.getMethod();
        if (method.getClassName().equals("java.lang.System")
                && (method.getName().equals("nanoTime") || method.getName().equals("exit"))) {
            call.setMethod(new MethodReference("web.WebSystem", method.getDescriptor()));
        }
    }
}
