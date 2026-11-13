.class public final synthetic Lbr/com/corridacerta/core/Insights$$ExternalSyntheticLambda0;
.super Ljava/lang/Object;
.source "D8$$SyntheticClass"

# interfaces
.implements Ljava/util/Comparator;


# direct methods
.method public synthetic constructor <init>()V
    .locals 0

    .line 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final compare(Ljava/lang/Object;Ljava/lang/Object;)I
    .locals 0

    .line 0
    check-cast p1, Lbr/com/corridacerta/core/Insights$Window;

    check-cast p2, Lbr/com/corridacerta/core/Insights$Window;

    invoke-static {p1, p2}, Lbr/com/corridacerta/core/Insights;->lambda$bestWindows$0(Lbr/com/corridacerta/core/Insights$Window;Lbr/com/corridacerta/core/Insights$Window;)I

    move-result p1

    return p1
.end method
