.class public final Lbr/com/corridacerta/Rota77Policy$Gate;
.super Ljava/lang/Object;
.source "Rota77Policy.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lbr/com/corridacerta/Rota77Policy;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x19
    name = "Gate"
.end annotation


# instance fields
.field private attempts:I

.field private key:Ljava/lang/String;

.field private last:J


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 89
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 90
    const-string v0, ""

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->key:Ljava/lang/String;

    .line 91
    const-wide/high16 v0, -0x4000000000000000L    # -2.0

    iput-wide v0, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->last:J

    .line 89
    return-void
.end method


# virtual methods
.method public allows(Ljava/lang/String;J)Z
    .locals 4

    .line 94
    iget-object v0, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->key:Ljava/lang/String;

    invoke-virtual {p1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    const/4 v1, 0x0

    if-nez v0, :cond_0

    iput-object p1, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->key:Ljava/lang/String;

    iput v1, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->attempts:I

    const-wide/high16 v2, -0x4000000000000000L    # -2.0

    iput-wide v2, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->last:J

    .line 95
    :cond_0
    iget p1, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->attempts:I

    const/4 v0, 0x3

    if-ge p1, v0, :cond_1

    iget-wide v2, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->last:J

    sub-long/2addr p2, v2

    const-wide/16 v2, 0x1f4

    cmp-long p1, p2, v2

    if-ltz p1, :cond_1

    const/4 p1, 0x1

    return p1

    :cond_1
    return v1
.end method

.method public attempted(J)V
    .locals 0

    .line 97
    iput-wide p1, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->last:J

    iget p1, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->attempts:I

    add-int/lit8 p1, p1, 0x1

    iput p1, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->attempts:I

    return-void
.end method

.method public gone()V
    .locals 1

    .line 98
    const-string v0, ""

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->key:Ljava/lang/String;

    const/4 v0, 0x0

    iput v0, p0, Lbr/com/corridacerta/Rota77Policy$Gate;->attempts:I

    return-void
.end method
