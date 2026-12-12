package com.example.markdowndesk.workspace.archive;
public final class ArchiveInlineJsDump {
    public static void main(String[] args){
        if (!"1".equals(System.getenv("PAT_TEST_APPROVED"))) {
            throw new IllegalStateException("Actual Pat approval for this delivery scope is required; no tests run.");
        }
        String a=ArchiveHighlightScript.boot(),b=ArchiveScrollScript.boot();
        System.out.print(a.substring("<script>".length(),a.length()-"</script>".length()));
        System.out.print("\n");
        System.out.print(b.substring("<script>".length(),b.length()-"</script>".length()));
    }
}