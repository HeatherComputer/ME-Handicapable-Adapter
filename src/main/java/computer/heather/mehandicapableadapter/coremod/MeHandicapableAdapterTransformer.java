package computer.heather.mehandicapableadapter.coremod;

import static org.objectweb.asm.Opcodes.ASM4;

import java.util.HashMap;
import java.util.function.BiFunction;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import net.minecraft.launchwrapper.IClassTransformer;


public class MeHandicapableAdapterTransformer implements IClassTransformer {

    private static final HashMap<String, BiFunction<Integer, ClassVisitor, ClassVisitor>> TRANSFORMERS = new HashMap<>();

    static {
        TRANSFORMERS.put("me.yrf.mcmods.capadapter.parts.PartAECapAdapter", PartTransformer::new);
    }

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (TRANSFORMERS.containsKey(name)) {
            System.out.println("Transforming class : " + name);
            ClassReader reader = new ClassReader(bytes);
            ClassWriter writer = new ClassWriter(reader, ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
            reader.accept(TRANSFORMERS.get(name).apply(ASM4, writer), 0);

            return writer.toByteArray();
        }
        return bytes;
    }


    /*
     * Transformer - couple things to do
     */

     public static class PartTransformer extends ClassVisitor{

        public PartTransformer(int api, ClassVisitor cv) {
            super(api, cv);
        }

        @Override
        public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
            System.out.println(name);
            if (!name.equals("updateConnectedNode")) return super.visitMethod(access, name, desc, signature, exceptions);
            return new UpdateConnectedNodeMethodVisitor(ASM4, super.visitMethod(access, name, desc, signature, exceptions));
        }

        private static class UpdateConnectedNodeMethodVisitor extends MethodVisitor {

            private boolean written = false;

            public UpdateConnectedNodeMethodVisitor(int api, MethodVisitor mv) {
                super(api, mv);
                System.out.println("Transforming method updateConnectedNode");

            }

            //We're safe to insert the extra instructions right after the fist line number in the target method.
            @Override
            public void visitLineNumber(int line, Label start) {
                super.visitLineNumber(line, start);
                if (!written) {
                    super.visitVarInsn(Opcodes.ILOAD, 3);

                    super.visitMethodInsn(Opcodes.INVOKESTATIC, "co/uk/mommyheather/mehandicapableadapter/util/ReceiveGasBoolStore",
                    "setBool", "(Z)V", false);

                    written = true;
                }
            }

            @Override
            public void visitMethodInsn(int opcode, String owner, String name, String desc, boolean itf) {
                //be VERY particular about where we inject
                //this method is called ONCE. So perfect targeting
                if ((opcode == Opcodes.INVOKESTATIC) && owner.equals("kotlin/jvm/internal/Intrinsics") && name.equals("areEqual") && desc.equals("(Ljava/lang/Object;Ljava/lang/Object;)Z")) {
                    //Get a handle on the existing other node
                    super.visitVarInsn(Opcodes.ALOAD, 0);
                    super.visitMethodInsn(Opcodes.INVOKESPECIAL, "me/yrf/mcmods/capadapter/parts/PartAECapAdapter", "getRemoteLinkNode", "()Lappeng/api/networking/IGridNode;", false);
                    //Now call our method.
                    super.visitMethodInsn(Opcodes.INVOKESTATIC, "computer.heather/mehandicapableadapter/util/ComparisonMaker", "hasActualConnection", "(Ljava/lang/Object;Ljava/lang/Object;Lappeng/api/networking/IGridNode;)Z", itf);
                }
                else super.visitMethodInsn(opcode, owner, name, desc, itf);
            }

        }
    }

}
