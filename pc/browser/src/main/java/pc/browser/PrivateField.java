package pc.browser;

import java.util.Collection;
import java.util.List;
import org.teavm.classlib.ReflectionContext;
import org.teavm.classlib.ReflectionSupplier;

/** Runs inside the TeaVM compiler: keeps the one private field that {@link Entity.MoreShips} sets back. */
public class PrivateField implements ReflectionSupplier {
    @Override
    public Collection<String> getAccessibleFields(ReflectionContext context, String className) {
        return className.equals("Entity.EntityManager") ? List.of("addMoreShip") : List.of();
    }
}
