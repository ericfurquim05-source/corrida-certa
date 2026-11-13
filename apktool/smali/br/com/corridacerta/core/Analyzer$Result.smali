.class public final Lbr/com/corridacerta/core/Analyzer$Result;
.super Ljava/lang/Object;
.source "Analyzer.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lbr/com/corridacerta/core/Analyzer;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x19
    name = "Result"
.end annotation


# instance fields
.field public levelHour:I

.field public levelKm:I

.field public levelRating:I

.field public profit:D

.field public profitPct:D

.field public final reasons:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;"
        }
    .end annotation
.end field

.field public rsHour:D

.field public rsKm:D

.field public verdict:I


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 32
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 35
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Lbr/com/corridacerta/core/Analyzer$Result;->reasons:Ljava/util/List;

    return-void
.end method


# virtual methods
.method public verdictLabel()Ljava/lang/String;
    .locals 2

    .line 38
    iget v0, p0, Lbr/com/corridacerta/core/Analyzer$Result;->verdict:I

    const/4 v1, 0x2

    if-ne v0, v1, :cond_0

    const-string v0, "ACEITA"

    goto :goto_0

    :cond_0
    const/4 v1, 0x1

    if-ne v0, v1, :cond_1

    const-string v0, "ANALISA"

    goto :goto_0

    :cond_1
    const-string v0, "RECUSA"

    :goto_0
    return-object v0
.end method
