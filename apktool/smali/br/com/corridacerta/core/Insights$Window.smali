.class public final Lbr/com/corridacerta/core/Insights$Window;
.super Ljava/lang/Object;
.source "Insights.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lbr/com/corridacerta/core/Insights;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x19
    name = "Window"
.end annotation


# instance fields
.field public final hours:I

.field public final startHour:I

.field public final stats:Lbr/com/corridacerta/core/Insights$Bucket;


# direct methods
.method constructor <init>(IILbr/com/corridacerta/core/Insights$Bucket;)V
    .locals 0

    .line 40
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 41
    iput p1, p0, Lbr/com/corridacerta/core/Insights$Window;->startHour:I

    .line 42
    iput p2, p0, Lbr/com/corridacerta/core/Insights$Window;->hours:I

    .line 43
    iput-object p3, p0, Lbr/com/corridacerta/core/Insights$Window;->stats:Lbr/com/corridacerta/core/Insights$Bucket;

    return-void
.end method


# virtual methods
.method public label()Ljava/lang/String;
    .locals 3

    .line 47
    new-instance v0, Ljava/lang/StringBuilder;

    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    iget v1, p0, Lbr/com/corridacerta/core/Insights$Window;->startHour:I

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "h\u2013"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    iget v1, p0, Lbr/com/corridacerta/core/Insights$Window;->startHour:I

    iget v2, p0, Lbr/com/corridacerta/core/Insights$Window;->hours:I

    add-int/2addr v1, v2

    rem-int/lit8 v1, v1, 0x18

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v0

    const-string v1, "h"

    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method
