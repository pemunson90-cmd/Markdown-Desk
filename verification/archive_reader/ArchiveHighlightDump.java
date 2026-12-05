package com.example.markdowndesk.workspace.archive;
public final class ArchiveHighlightDump {
  public static void main(String[] args){
        if (!"1".equals(System.getenv("PAT_TEST_APPROVED"))) {
            throw new IllegalStateException("Actual Pat approval for this delivery scope is required; no tests run.");
        }
    String html=ArchiveHighlightScript.boot();
    System.out.print(html.substring("<script>".length(),html.length()-"</script>".length()));
  }
}
