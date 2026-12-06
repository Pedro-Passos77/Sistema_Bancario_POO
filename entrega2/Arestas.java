import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Mede arestas do fluxo intraprocedimental normal no bytecode das classes selecionadas. */
public class Arestas implements Opcodes {
 static final Set<String> hits=new TreeSet<>();
 public static synchronized void hit(String id){hits.add(id);}
 static {Runtime.getRuntime().addShutdownHook(new Thread(()->{try{Files.write(Path.of("build/percorridas.txt"),hits);}catch(Exception e){throw new RuntimeException(e);}}));}
 static InsnList probe(String id, List<String> all){all.add(id);InsnList p=new InsnList();p.add(new LdcInsnNode(id));p.add(new MethodInsnNode(INVOKESTATIC,"Arestas","hit","(Ljava/lang/String;)V",false));return p;}
 public static void main(String[] args)throws Exception{
 List<String> all=new ArrayList<>();
 for(String name:args){Path file=Path.of(name);ClassNode c=new ClassNode();new ClassReader(Files.readAllBytes(file)).accept(c,ClassReader.EXPAND_FRAMES);
 for(MethodNode m:c.methods){Set<AbstractInsnNode> starts=new HashSet<>(); for(AbstractInsnNode a:m.instructions.toArray()) if(a instanceof JumpInsnNode){AbstractInsnNode t=((JumpInsnNode)a).label;while(t!=null && t.getOpcode()<0)t=t.getNext();starts.add(t);} int idx=0;for(AbstractInsnNode i:m.instructions.toArray()){int op=i.getOpcode();if(op<0)continue; AbstractInsnNode successor=i.getNext();while(successor!=null && successor.getOpcode()<0)successor=successor.getNext();if(!(i instanceof JumpInsnNode) && op!=ATHROW && !(op>=IRETURN && op<=RETURN) && !starts.contains(successor) && op!=TABLESWITCH && op!=LOOKUPSWITCH)continue;
 String key=c.name+" "+m.name+m.desc+" "+idx++; if(op==TABLESWITCH||op==LOOKUPSWITCH)throw new IllegalStateException("switch");
 if(i instanceof JumpInsnNode && op!=GOTO){JumpInsnNode j=(JumpInsnNode)i;LabelNode target=j.label,taken=new LabelNode(),next=new LabelNode();j.label=taken;InsnList ins=probe(key+" F",all);ins.add(new JumpInsnNode(GOTO,next));ins.add(taken);ins.add(probe(key+" T",all));ins.add(new JumpInsnNode(GOTO,target));ins.add(next);m.instructions.insert(i,ins);}
 else if(op==GOTO||op==ATHROW||(op>=IRETURN&&op<=RETURN))m.instructions.insertBefore(i,probe(key+" exit/jump",all));
 else m.instructions.insert(i,probe(key+" next",all));}}
 ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_FRAMES);c.accept(w);Path out=Path.of("build/arestas",c.name+".class");Files.createDirectories(out.getParent());Files.write(out,w.toByteArray());}
 Files.write(Path.of("build/possiveis.txt"),all);}
}
