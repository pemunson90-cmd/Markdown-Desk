import com.sun.source.tree.*;
import java.nio.file.*;
import java.util.*;
public final class ExtractEditorSearch {
    public static void main(String[] args)throws Exception {
        if (!"1".equals(System.getenv("PAT_TEST_APPROVED"))) {
            throw new IllegalStateException("Actual Pat approval for this delivery scope is required; no tests run.");
        }
        ParsedJavaSource source=ParsedJavaSource.parse(Path.of(args[0]));
        Set<String> wanted=new HashSet<>(List.of("cancelEditorSearch","editorSearchDialog","editorSearchPageDialog","editorPendingReplacement","editorReplacementRevision","editorSearchGeneration","editorSearchSession","editorSearchDebounce","editorLastQuery","editorLastOptions","editorLastRevision","editorLastEmpty","EDITOR_SEARCH_WORKER","editorSearchWorker","sameEditorQuery","updateSearchCount","runEditorSearch","editorSearchCurrent","applyEditorSearch","navigateEditorSearchMatch","showEditorSearchPage","clearSearchHighlights","findNext","showSearchMatches","replaceOne","replaceAll"));
        StringBuilder members=new StringBuilder();
        for(Tree t:source.unit.getTypeDecls())if(t instanceof ClassTree)for(Tree m:((ClassTree)t).getMembers()){
            String name=m instanceof MethodTree?((MethodTree)m).getName().toString():m instanceof VariableTree?((VariableTree)m).getName().toString():"";
            if(wanted.remove(name))members.append(source.raw(m)).append('\n');
        }
        if(!wanted.isEmpty())throw new AssertionError("Missing members "+wanted);
        Files.writeString(Path.of(args[2]),Files.readString(Path.of(args[1])).replace("/* MEMBERS */",members));
    }
}
