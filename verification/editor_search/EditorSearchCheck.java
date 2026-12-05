package com.example.markdowndesk;

public final class EditorSearchCheck {
    static final SearchEngine.Options REGEX=new SearchEngine.Options(true,false,true);
    static final SearchEngine.Options LITERAL=new SearchEngine.Options(false,false,false);
    static EditorSearch.Budget budget(){return new EditorSearch.Budget(()->false);}
    static void check(boolean value,String label){if(!value)throw new AssertionError(label);}
    static void edit(String source,String query,String replacement,SearchEngine.Options options,int a,int b,String expected){
        EditorSearch.Edit e=EditorSearch.replaceOne(source,query,replacement,options,a,b,budget()).edit;
        check(e!=null && (source.substring(0,e.start)+e.text+source.substring(e.end)).equals(expected),query+" replacement");
    }
    public static void main(String[] args){
        if (!"1".equals(System.getenv("PAT_TEST_APPROVED"))) {
            throw new IllegalStateException("Actual Pat approval for this delivery scope is required; no tests run.");
        }
        edit("xfoo", "(?<=x)foo", "bar", REGEX,1,4,"xbar");
        edit("xfoo!", "(?<=x)(?<word>foo)(?=!)", "${word}-$1", REGEX,1,4,"xfoo-foo!");
        edit("bobcat cat", "cat", "dog",new SearchEngine.Options(true,true,false),3,6,"bobcat dog");
        check(EditorSearch.replaceOne("bobcat","cat","dog",new SearchEngine.Options(true,true,false),3,6,budget()).edit==null,"whole word cannot replace partial word");
        edit("one two one","one","X",LITERAL,11,11,"X two one");
        edit("cat", "cat", "$1\\x", LITERAL,0,3,"$1\\x");
        edit("ab", "(?=b)", "X",REGEX,1,1,"aXb");
        edit("ab", "(a)(b)", "$12-$02-$0",REGEX,0,2,"a2-b-ab");
        edit("b", "(a)?b", "$1!",REGEX,0,1,"!");
        EditorSearch.Result first=EditorSearch.scan("a\nb","^",REGEX,0,-1,0,budget());
        check(first.total==2 && first.next.start==0,"first empty match not skipped");
        EditorSearch.Result next=EditorSearch.scan("a\nb","^",REGEX,0,0,0,budget());
        check(next.next.start==2,"empty match progresses");
        check(EditorSearch.scan("a\nb","^",REGEX,2,2,0,budget()).next.start==0,"empty match wraps");
        check(EditorSearch.scan("a","$",REGEX,1,1,0,budget()).next.start==1,"sole empty match wraps safely");
        check(EditorSearch.snippet("\nabc",0).equals(""),"leading newline snippet");
        check(EditorSearch.snippet("\nabc",1).equals("abc"),"following line snippet");
        check(EditorSearch.snippet("",0).equals(""),"empty source snippet");
        String many="a ".repeat(1200);
        EditorSearch.Result page=EditorSearch.scan(many,"a",LITERAL,2200,-1,1100,budget());
        check(page.total==1200 && page.page.size()==100 && page.highlights.size()==500,"complete count, bounded view lists");
        check(page.page.get(0).start==2200 && page.next.start==2200,"last page and navigation beyond highlight cap");
        check(EditorSearch.scan("é\r\nÉ élan","é",new SearchEngine.Options(false,true,false),0,-1,0,budget()).total==2,"Unicode and CRLF parity");
        EditorSearch.Edit all=EditorSearch.replaceAll("x12 x34","x([0-9]+)","$1!",REGEX,budget()).edit;
        check(all.count==2&&all.text.equals("12! 34!"),"replace all captures");
        try{EditorSearch.scan("aaaaab","(a+)+$",REGEX,0,-1,0,new EditorSearch.Budget(()->false,5));throw new AssertionError("budget ignored");}catch(EditorSearch.Limited expected){}
        try{EditorSearch.replaceAll("aaa","a","b",LITERAL,new EditorSearch.Budget(()->true));throw new AssertionError("cancel ignored");}catch(EditorSearch.Limited expected){}
        try{EditorSearch.replaceOne("abc","(abc)","$2",REGEX,0,3,budget());throw new AssertionError("invalid capture accepted");}catch(IndexOutOfBoundsException expected){}
        try{EditorSearch.replaceOne("a".repeat(10000),"(a+)","$1".repeat(2000),REGEX,0,10000,budget());throw new AssertionError("huge capture expansion accepted");}catch(EditorSearch.Limited expected){}
        System.out.println("PASS editor matching, full-context replacement, empty-match progression, paging and budgets");
    }
}
