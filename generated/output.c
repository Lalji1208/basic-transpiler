#include <stdio.h>

int main() {
    line10:
    printf("%d\n", 1);
    line20:
    goto line50;
    line30:
    printf("%d\n", 99);
    line40:
    return 0;
    line50:
    printf("%d\n", 2);
    line60:
    return 0;
    
    return 0;
}
