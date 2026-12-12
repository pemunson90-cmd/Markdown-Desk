package com.example.markdowndesk;
import android.content.*;import android.database.Cursor;import android.net.Uri;import android.os.*;
import java.io.*;import java.nio.*;import java.nio.channels.*;import java.nio.file.*;import java.lang.reflect.*;import java.util.*;import java.util.concurrent.*;import java.util.concurrent.atomic.*;
final class DocxPublicationCheck {
 static int checks;static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
 interface Work{void run()throws Exception;}
 static void fails(Work work)throws Exception{try{work.run();throw new AssertionError("accepted");}catch(IOException|IllegalArgumentException|IllegalStateException|RejectedExecutionException expected){checks++;}}
 static Object field(Object target,String name)throws Exception{Field f=(target==null?DocumentDocxExport.class:target.getClass()).getDeclaredField(name);f.setAccessible(true);return f.get(target);}
 static ExecutorService pool()throws Exception{return (ExecutorService)field(null,"worker");}
 static Handler main()throws Exception{return(Handler)field(null,"main");}
 static void await(CountDownLatch latch)throws InterruptedException{if(!latch.await(5,TimeUnit.SECONDS))throw new AssertionError("fixture timeout");}
 static void done()throws Exception{long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);while(true)try{pool().submit(()->{}).get(5,TimeUnit.SECONDS);return;}catch(RejectedExecutionException full){if(System.nanoTime()>deadline)throw full;Thread.sleep(1);}}
 static final class ClosingChannel extends FileChannel {
  final boolean forceFailure,closeFailure;boolean writeFailure;int closes,writes;long physicallyWritten;
  ClosingChannel(boolean forceFailure,boolean closeFailure){this.forceFailure=forceFailure;this.closeFailure=closeFailure;}
  protected void implCloseChannel()throws IOException{closes++;if(closeFailure)throw new IOException("logical closed before physical close failure");}
  public void force(boolean metadata)throws IOException{if(forceFailure)throw new IOException("force");}
  public int write(ByteBuffer b)throws IOException{writes++;int n=b.remaining();if(writeFailure){int partial=Math.max(1,n/2);physicallyWritten+=partial;b.position(b.position()+partial);throw new IOException("partial stage write");}physicallyWritten+=n;b.position(b.limit());return n;}
  public int write(ByteBuffer b,long p)throws IOException{return write(b);}public long write(ByteBuffer[]b,int o,int n)throws IOException{long total=0;for(int i=o;i<o+n;i++)total+=write(b[i]);return total;}
  public int read(ByteBuffer b){return -1;}public int read(ByteBuffer b,long p){return -1;}public long read(ByteBuffer[]b,int o,int n){return -1;}
  public long position(){return 0;}public FileChannel position(long p){return this;}public long size(){return 0;}public FileChannel truncate(long n){return this;}
  public long transferTo(long p,long c,WritableByteChannel t){return 0;}public long transferFrom(ReadableByteChannel s,long p,long c){return 0;}
  public MappedByteBuffer map(MapMode m,long p,long s){throw new UnsupportedOperationException();}public FileLock lock(long p,long s,boolean shared){throw new UnsupportedOperationException();}public FileLock tryLock(long p,long s,boolean shared){throw new UnsupportedOperationException();}
 }
 static void closeWitnessChecks()throws Exception {
  for(boolean closeFailure:new boolean[]{false,true}){
   App app=new App();DocxStage stage=DocxStage.create(app.cache);FileChannel original=(FileChannel)field(stage,"writer");original.close();ClosingChannel replacement=new ClosingChannel(!closeFailure,closeFailure);Field writer=DocxStage.class.getDeclaredField("writer");writer.setAccessible(true);writer.set(stage,replacement);
   fails(()->stage.output().close());check(!replacement.isOpen()&&replacement.closes==1,"channel logical state closes before impl failure");
   check(stage.disposed()!=closeFailure,"normal close is witness; false isOpen after throw is not");
   if(!closeFailure)stage.cleanup();else fails(stage::cleanup);
  }
 }
 static void partialStageChecks()throws Exception {
  App app=new App();DocxStage stage=DocxStage.create(app.cache);((FileChannel)field(stage,"writer")).close();ClosingChannel replacement=new ClosingChannel(false,false);replacement.writeFailure=true;Field writer=DocxStage.class.getDeclaredField("writer");writer.setAccessible(true);writer.set(stage,replacement);OutputStream output=stage.output();byte[] bytes=new byte[5*1024*1024];fails(()->output.write(bytes));fails(()->output.write(bytes));check(replacement.writes==1&&replacement.physicallyWritten<=DocxStage.MAX,"partial exception cannot refund attempted-write allowance");output.close();stage.cleanup();
 }
 static final Uri DEST=Uri.parse("content://provider/document/destination"),SOURCE=Uri.parse("content://provider/document/source");
 static final class Resolver extends ContentResolver {
  final Map<String,byte[]> data=new HashMap<>();int writers,inputs,closes,inputCloses,cursorCloses;String fatal;boolean checkedWrite,checkedReadback,zeroMetadata,failWrite,failFlush,failClose,badHash,shortRead,extraRead,nullInput,nullOutput,readClose,queryNull,queryClose,metadataDirectory;CountDownLatch entered,release;
  Resolver(){data.put(DEST.toString(),new byte[0]);data.put(SOURCE.toString(),new byte[]{7,8});}
  public Cursor query(Uri uri,String[]p,String s,String[]a,String o){if(queryNull)return null;return new Cursor(){int row;public boolean moveToNext(){return row++==0;}public int getColumnIndex(String n){return n.equals("mime_type")?0:1;}public boolean isNull(int c){return false;}public String getString(int c){if("getter".equals(fatal))throw new AssertionError("getter fixture");return metadataDirectory?"vnd.android.document/directory":"application/vnd.openxmlformats-officedocument.wordprocessingml.document";}public long getLong(int c){return zeroMetadata?0:data.getOrDefault(uri.toString(),new byte[0]).length;}public void close(){cursorCloses++;if(queryClose)throw new IllegalStateException("close");}};}
  public InputStream openInputStream(Uri uri){inputs++;if(nullInput)return null;byte[] bytes=data.getOrDefault(uri.toString(),new byte[0]);if(inputs>1){if(badHash&&bytes.length>0){bytes=bytes.clone();bytes[0]^=1;}if(shortRead)bytes=Arrays.copyOf(bytes,Math.max(0,bytes.length-1));if(extraRead)bytes=Arrays.copyOf(bytes,bytes.length+1);}final ByteArrayInputStream input=new ByteArrayInputStream(bytes);return new InputStream(){public int read()throws IOException{if("read".equals(fatal))throw new AssertionError("read fixture");return input.read();}public int read(byte[]b,int o,int n)throws IOException{if(checkedReadback&&inputs>1)throw new IOException("checked readback");if("readback".equals(fatal)&&inputs>1)throw new AssertionError("readback fixture");return input.read(b,o,n);}public void close()throws IOException{inputCloses++;if(readClose)throw new IOException("close");}};}
  public OutputStream openOutputStream(Uri uri,String mode){writers++;check(mode.equals("w"),"one explicit mode");if(nullOutput)return null;return new OutputStream(){final ByteArrayOutputStream bytes=new ByteArrayOutputStream();public void write(int b)throws IOException{write(new byte[]{(byte)b});}public synchronized void write(byte[]b,int o,int n)throws IOException{if(entered!=null){entered.countDown();try{await(release);}catch(InterruptedException bad){throw new AssertionError(bad);}}bytes.write(b,o,failWrite||checkedWrite?n/2:n);data.put(uri.toString(),bytes.toByteArray());if(checkedWrite)throw new IOException("checked partial write");if(failWrite)throw new IllegalStateException("partial");if("write".equals(fatal))throw new AssertionError("write fixture");}public void flush()throws IOException{if(failFlush)throw new IOException("flush");}public void close()throws IOException{closes++;data.put(uri.toString(),bytes.toByteArray());if(failClose)throw new IOException("close");}};}

 }
 static final class App extends Context {final File cache;final Resolver resolver=new Resolver();App()throws IOException{cache=Files.createTempDirectory("docx-publication-").toFile();}public File getCacheDir(){return cache;}public ContentResolver getContentResolver(){return resolver;}}
 static DocxStage stage(File cache)throws Exception{DocxStage stage=DocxStage.create(cache);MarkdownDocx.Result result=MarkdownDocx.export("# Captured\n\nbody 😀","Captured",stage.output(),MarkdownDocx.Limits.defaults(),()->{});stage.seal(result,()->{});return stage;}
 static void stageChecks()throws Exception {
  App app=new App();DocxStage first=stage(app.cache);check(first.length()>0&&first.disposed(),"real reviewed core durable stage");File outside=new File(app.cache,"history.keep");Files.write(outside.toPath(),new byte[]{9});first.cleanup();check(Files.readAllBytes(outside.toPath())[0]==9,"private sibling unchanged");
  DocxStage orphan=stage(app.cache);DocxStage replacement=DocxStage.create(app.cache);replacement.output().close();replacement.cleanup();check(orphan.disposed(),"recognized orphan replaced only after cleanup");
  File root=new File(app.cache,"md-docx-stage-v1");Files.write(new File(root,"unknown").toPath(),new byte[]{4});fails(()->DocxStage.create(app.cache));check(new File(root,"unknown").exists(),"unknown namespace member retained");Files.delete(new File(root,"unknown").toPath());
  File link=new File(root,UUID.randomUUID()+".stage");Files.createSymbolicLink(link.toPath(),outside.toPath());fails(()->DocxStage.create(app.cache));check(link.exists()&&Files.readAllBytes(outside.toPath())[0]==9,"symlink refused without deleting target");Files.delete(link.toPath());
  File oversized=new File(root,UUID.randomUUID()+".stage");try(RandomAccessFile sparse=new RandomAccessFile(oversized,"rw")){sparse.setLength(DocxStage.MAX+1);}fails(()->DocxStage.create(app.cache));check(oversized.length()==DocxStage.MAX+1,"oversize orphan not adopted or erased");Files.delete(oversized.toPath());
  DocxStage duplicate=stage(app.cache);File second=new File(root,UUID.randomUUID()+".stage");Files.write(second.toPath(),new byte[0]);fails(()->DocxStage.create(app.cache));duplicate.cleanup();check(second.exists(),"duplicate namespace refusal never deletes another member");Files.delete(second.toPath());
  DocxStage bounded=DocxStage.create(app.cache);OutputStream stream=bounded.output();byte[] bytes=new byte[65536];for(int i=0;i<128;i++)stream.write(bytes);fails(()->stream.write(1));stream.close();check(((File)field(bounded,"file")).length()==8L*1024*1024,"attempted write cap before allocation/write");bounded.cleanup();
  DocxStage tamper=stage(app.cache);File path=(File)field(tamper,"file");byte[] raw=Files.readAllBytes(path.toPath());raw[0]^=1;Files.write(path.toPath(),raw);fails(()->tamper.openVerified(()->{}));tamper.cleanup();
 }
 static void adapterChecks()throws Exception {
  for(String mode:Arrays.asList("success","exact","id","nonempty","lying-size","null-input","null-output","write","flush","close","hash","short","extra","read-close","query-null","query-close","directory")){
   App app=new App();Resolver r=app.resolver;DocxStage stage=stage(app.cache);Uri destination=DEST;List<Uri> protectedUris=Collections.singletonList(SOURCE);
   if(mode.equals("exact"))protectedUris=Collections.singletonList(DEST);if(mode.equals("id"))protectedUris=Collections.singletonList(Uri.parse(DEST.toString()+"?other=1"));
   if(mode.equals("nonempty")||mode.equals("lying-size")){r.data.put(DEST.toString(),new byte[]{5});r.zeroMetadata=mode.equals("lying-size");}
   r.nullInput=mode.equals("null-input");r.nullOutput=mode.equals("null-output");r.failWrite=mode.equals("write");r.failFlush=mode.equals("flush");r.failClose=mode.equals("close");r.badHash=mode.equals("hash");r.shortRead=mode.equals("short");r.extraRead=mode.equals("extra");r.readClose=mode.equals("read-close");r.queryNull=mode.equals("query-null");r.queryClose=mode.equals("query-close");r.metadataDirectory=mode.equals("directory");
   final List<Uri> protectedSet=protectedUris;
   if(mode.equals("success")){DocxNewCopy.VerifiedCopy copy=DocxNewCopy.publish(r,app,stage,destination,protectedSet,()->{});check(copy.length==r.data.get(DEST.toString()).length&&r.inputs==2&&r.closes==1,"binary readback follows sole close");try(java.util.zip.ZipInputStream zip=new java.util.zip.ZipInputStream(new ByteArrayInputStream(r.data.get(DEST.toString())))){int count=0;while(zip.getNextEntry()!=null){zip.readAllBytes();count++;}check(count==7,"actual provider ZIP contents");}String artifact=System.getProperty("docx.fixture");if(artifact!=null)Files.write(Path.of(artifact),r.data.get(DEST.toString()));}
   else fails(()->DocxNewCopy.publish(r,app,stage,destination,protectedSet,()->{}));
   check(r.writers<=1,"no fallback or repeat output open");if(Arrays.asList("exact","id","nonempty","lying-size","null-input","read-close","query-null","query-close","directory").contains(mode))check(r.writers==0,"unsafe destination refused before writer");check(Arrays.equals(r.data.get(SOURCE.toString()),new byte[]{7,8}),"source unchanged");stage.cleanup();
  }
 }
 static void errorClosureChecks()throws Exception {
  for(String phase:Arrays.asList("getter","read","readback","write")){
   App app=new App();app.resolver.fatal=phase;DocxStage stage=stage(app.cache);try{DocxNewCopy.publish(app.resolver,app,stage,DEST,Collections.singletonList(SOURCE),()->{});throw new AssertionError("fatal provider accepted");}catch(AssertionError expected){check(expected.getMessage().contains("fixture"),"finite provider Error propagated");}
   if(phase.equals("getter"))check(app.resolver.cursorCloses==1&&app.resolver.writers==0,"getter Error finally closes cursor before writer");
   else if(phase.equals("read"))check(app.resolver.inputCloses==1&&app.resolver.writers==0,"empty-read Error finally closes input before writer");
   else check(app.resolver.closes==1&&app.resolver.inputCloses==(phase.equals("readback")?2:1),"Error closes owned streams");
   check(stage.disposed(),"stage reader closed after fatal provider");stage.cleanup();
  }
 }
 static DocumentDocxExport.Ticket start(App app,AtomicReference<DocumentDocxExport.Offer> offer,AtomicReference<DocumentDocxExport.Failure> failure){return DocumentDocxExport.tryStart(app,()->new DocumentDocxExport.Capture("# Captured\n\nbody","Captured.md",SOURCE,Collections.singletonList(SOURCE)),offer::set,failure::set);}
 static void coordinatorChecks()throws Exception {
  AtomicReference<DocumentDocxExport.Offer> offer=new AtomicReference<>();AtomicReference<DocumentDocxExport.Failure> failure=new AtomicReference<>();App app=new App();DocumentDocxExport.Ticket ticket=start(app,offer,failure);AtomicInteger copied=new AtomicInteger();check(DocumentDocxExport.tryStart(app,()->{copied.incrementAndGet();return null;},x->{},x->{})==null&&copied.get()==0,"busy admission before supplier/copy");done();check(field(ticket,"capture")==null&&offer.get()==null,"queued ready has no source Capture");main().drain();check(offer.get()!=null&&field(ticket,"ready")==null&&field(ticket,"generationFailure")==null,"picker offer source/UI callback free");AtomicReference<DocumentDocxExport.Completion> completion=new AtomicReference<>();ticket.publish(DEST,Collections.singletonList(SOURCE),completion::set);done();check(completion.get()==null&&field(null,"owner")==ticket,"queued completion owns slot");main().drain();check(completion.get().verified&&field(null,"owner")==null,"verified completion after physical work/delivery");final DocumentDocxExport.Ticket stale=ticket;fails(()->stale.publish(DEST,Collections.emptyList(),x->{}));
  App blocked=new App();blocked.resolver.entered=new CountDownLatch(1);blocked.resolver.release=new CountDownLatch(1);ticket=start(blocked,offer,failure);done();main().drain();ticket.publish(DEST,Collections.emptyList(),completion::set);await(blocked.resolver.entered);try{ticket.cancel();check(field(ticket,"completion")==null,"cancel clears UI while provider blocked");check(start(new App(),offer,failure)==null,"retired physical writer stays busy");ExecutorService safe=Executors.newSingleThreadExecutor();try{check(safe.submit(()->true).get(1,TimeUnit.SECONDS),"safe save independent");}finally{safe.shutdownNow();}}finally{blocked.resolver.release.countDown();}done();check(field(null,"owner")==ticket,"cancelled queued completion still owns slot");main().drain();check(field(null,"owner")==null,"discarded completion releases slot");
  ticket=start(new App(),offer,failure);done();ticket.cancel();check(field(ticket,"ready")==null,"queued ready cancellation clears callback");done();main().drain();check(field(null,"owner")==null,"queued ready discarded after cleanup");
  DocumentDocxExport.tryStart(new App(),()->new DocumentDocxExport.Capture("text","t",null,Collections.emptyList()),x->{throw new IllegalStateException("ready consumer");},x->{});done();fails(()->main().drain());done();check(field(null,"owner")==null,"ready callback throw finally cleans and releases");
  DocumentDocxExport.Ticket throwing=start(new App(),offer,failure);done();main().drain();throwing.publish(DEST,Collections.emptyList(),x->{throw new IllegalStateException("completion consumer");});done();fails(()->main().drain());check(field(null,"owner")==null,"completion consumer throw releases only finished owner");
  android.system.Os.failSync=true;failure.set(null);try{start(new App(),offer,failure);done();main().drain();check(failure.get()!=null&&field(null,"owner")==null,"fsync failure with successful close never offers and can retire");}finally{android.system.Os.failSync=false;}
  Handler.reject=true;try{start(new App(),offer,failure);done();check(field(null,"owner")==null,"Handler rejection cleanup releases owner");}finally{Handler.reject=false;}
  CharSequence tooLarge=new CharSequence(){public int length(){return 1048577;}public char charAt(int i){return 'x';}public CharSequence subSequence(int a,int b){throw new AssertionError();}public String toString(){throw new AssertionError("copied oversized source");}};fails(()->new DocumentDocxExport.Capture(tooLarge,"t",null,Collections.emptyList()));fails(()->new DocumentDocxExport.Capture("😀".repeat(262145),"t",null,Collections.emptyList()));
 }
 static long descriptors(File file)throws Exception {
  try(java.util.stream.Stream<Path> paths=Files.list(Path.of("/proc/self/fd"))){return paths.filter(path->{try{return Files.readSymbolicLink(path).toString().equals(file.getPath());}catch(IOException raced){return false;}}).count();}
 }
 static void reviewStage()throws Exception {
  App app=new App();DocxStage stage=stage(app.cache);File path=(File)field(stage,"file");long before=descriptors(path);AssertionError signal=new AssertionError("finite verifier cancellation");
  try{stage.openVerified(()->{throw signal;});throw new AssertionError("accepted");}catch(AssertionError error){check(error==signal,"original finite Error propagated");}
  check(descriptors(path)==before&&stage.disposed(),"verification Error closes actual descriptor before cleanup");stage.cleanup();
  Method transfer=DocxStage.class.getDeclaredMethod("takeCreated",File.class,File.class,FileChannel.class);transfer.setAccessible(true);
  File badDirectory=new File(app.cache,"md-docx-stage-v1"){@Override public Path toPath(){throw new AssertionError("constructor");}};
  File file=new File(app.cache,"constructor.stage");try(FileChannel channel=FileChannel.open(file.toPath(),StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)){
   try{transfer.invoke(null,badDirectory,file,channel);throw new AssertionError("constructor accepted");}catch(InvocationTargetException expected){check(expected.getCause() instanceof AssertionError,"constructor Error propagated");}
   check(descriptors(file)==0,"post-open constructor Error closes actual channel");
  }
  ClosingChannel badClose=new ClosingChannel(false,true);try{transfer.invoke(null,badDirectory,file,badClose);throw new AssertionError("accepted");}catch(InvocationTargetException expected){Throwable primary=expected.getCause();check(primary instanceof AssertionError&&Arrays.stream(primary.getSuppressed()).anyMatch(x->x instanceof DocxStage.DisposalFailure),"constructor failed close preserved as suppressed uncertainty");}
 }
 static void reviewStageClose()throws Exception {
  App app=new App();DocumentDocxExport.Ticket ticket=start(app,new AtomicReference<>(),new AtomicReference<>());done();DocxStage stage=(DocxStage)field(ticket,"stage");ClosingChannel closeFailure=new ClosingChannel(false,true);fails(()->stage.new ReadHandle(closeFailure).close());check(!closeFailure.isOpen()&&!stage.disposed(),"read close logical state not a disposal witness");ticket.cancel();done();main().drain();check(field(null,"owner")==ticket&&((File)field(stage,"file")).exists(),"unknown read close keeps admission/stage and cannot unlink");check(start(new App(),new AtomicReference<>(),new AtomicReference<>())==null,"read-close uncertainty cannot mint new stage");
 }
 static void reviewSupplier()throws Exception {
  App app=new App();AtomicReference<Object> ticket=new AtomicReference<>();AssertionError failure=new AssertionError("supplier");try{DocumentDocxExport.tryStart(app,()->{try{ticket.set(field(null,"owner"));}catch(Exception e){throw new AssertionError(e);}throw failure;},x->{},x->{});throw new AssertionError("accepted");}catch(AssertionError error){check(error==failure,"supplier Error propagated");}
  check(field(null,"owner")==null&&field(ticket.get(),"capture")==null&&field(ticket.get(),"ready")==null&&field(ticket.get(),"generationFailure")==null&&(int)field(ticket.get(),"physical")==0,"unused supplier Error clears source/UI/owner");
  AtomicReference<DocumentDocxExport.Offer> offer=new AtomicReference<>();DocumentDocxExport.Ticket next=start(app,offer,new AtomicReference<>());check(next!=null,"next admission succeeds");done();main().drain();check(offer.get()!=null,"next generation works after supplier Error");next.cancel();done();check(field(null,"owner")==null,"next cleanup retires");
 }
 static void reviewPhase()throws Exception {
  for(String mode:Arrays.asList("write","flush","verify")){
   App app=new App();app.resolver.checkedWrite=mode.equals("write");app.resolver.failFlush=mode.equals("flush");app.resolver.checkedReadback=mode.equals("verify");AtomicReference<DocumentDocxExport.Offer> offer=new AtomicReference<>();DocumentDocxExport.Ticket ticket=start(app,offer,new AtomicReference<>());done();main().drain();AtomicReference<DocumentDocxExport.Completion> completion=new AtomicReference<>();ticket.publish(DEST,Collections.emptyList(),completion::set);done();main().drain();DocumentDocxExport.Problem expected=mode.equals("verify")?DocumentDocxExport.Problem.VERIFY:DocumentDocxExport.Problem.WRITE;check(completion.get()!=null&&!completion.get().verified&&completion.get().failure.problem==expected,"checked "+mode+" phase classification");check(completion.get().failure.destinationMayContainPartialCopy&&app.resolver.closes==1&&field(null,"owner")==null,"checked phase preserves partial/close/retirement");
  }
 }
 static void reviewCancellation()throws Exception {
  App app=new App();DocxStage stage=stage(app.cache);MarkdownDocx.ExportException cancellation=new MarkdownDocx.ExportException(MarkdownDocx.Failure.CANCELLED);try{DocxNewCopy.publish(app.resolver,app,stage,DEST,Collections.emptyList(),()->{if(app.resolver.writers>0)throw cancellation;});throw new AssertionError("accepted");}catch(MarkdownDocx.ExportException expected){check(expected==cancellation,"typed cancellation remains unwrapped");}check(app.resolver.closes==1,"cancel still closes sole writer");stage.cleanup();
 }
 static void isolated(String mode)throws Exception {
  AtomicReference<DocumentDocxExport.Offer> offer=new AtomicReference<>();AtomicReference<DocumentDocxExport.Failure> failure=new AtomicReference<>();App app=new App();
  if(mode.equals("worker-reject")){pool().shutdown();fails(()->start(app,offer,failure));check(field(null,"owner")==null,"worker rejection leaves no source/owner");return;}
  if(mode.equals("directory-close")){
   android.system.Os.failClose=true;DocumentDocxExport.Ticket ticket=start(app,offer,failure);done();main().drain();check(offer.get()==null&&failure.get()!=null&&failure.get().problem==DocumentDocxExport.Problem.UNCERTAIN_IO,"actual directory close failure no picker");check(field(null,"owner")==ticket,"uncertain directory descriptor retains DOCX slot");ticket.cancel();check(start(new App(),offer,failure)==null,"new Activity cannot clear physical uncertainty");return;
  }
  if(mode.equals("error-write")||mode.equals("error-close")){
   CountDownLatch fatalSeen=new CountDownLatch(1);Thread.setDefaultUncaughtExceptionHandler((thread,error)->{if(error instanceof AssertionError)fatalSeen.countDown();});app.resolver.fatal="write";app.resolver.failClose=mode.equals("error-close");DocumentDocxExport.Ticket ticket=start(app,offer,failure);done();main().drain();ticket.publish(DEST,Collections.emptyList(),x->{throw new AssertionError("must not report fatal success");});await(fatalSeen);done();check(app.resolver.closes==1&&field(ticket,"completion")==null,"fatal writer closes output and clears UI callback");check((field(null,"owner")==ticket)==mode.equals("error-close"),"fatal close uncertainty distinguished from successful close");return;
  }
  app.resolver.checkedWrite=mode.equals("review-phase-close");app.resolver.failClose=true;DocumentDocxExport.Ticket ticket=start(app,offer,failure);done();main().drain();AtomicReference<DocumentDocxExport.Completion> completion=new AtomicReference<>();ticket.publish(DEST,Collections.emptyList(),completion::set);done();main().drain();check(!completion.get().verified&&completion.get().failure.problem==DocumentDocxExport.Problem.UNCERTAIN_IO,"provider close error never verifies");check(field(null,"owner")==ticket,"unproven provider close retains process slot");ticket.cancel();check(field(ticket,"completion")==null&&start(new App(),offer,failure)==null,"UI disposal cannot mint new writer");
 }
 public static void main(String[]args)throws Exception {
        if (!"1".equals(System.getenv("PAT_TEST_APPROVED"))) {
            throw new IllegalStateException("Actual Pat approval for this delivery scope is required; no tests run.");
        }Looper.getMainLooper();try{if(args.length>0){if(args[0].equals("review-stage"))reviewStage();else if(args[0].equals("review-supplier"))reviewSupplier();else if(args[0].equals("review-phase"))reviewPhase();else if(args[0].equals("review-stage-close"))reviewStageClose();else if(args[0].equals("review-cancel"))reviewCancellation();else isolated(args[0]);}else{stageChecks();closeWitnessChecks();partialStageChecks();adapterChecks();errorClosureChecks();coordinatorChecks();}System.out.println("PASS DOCX publication "+checks+" checks "+Arrays.toString(args));}finally{pool().shutdownNow();check(pool().awaitTermination(5,TimeUnit.SECONDS),"worker terminates");}}
}
