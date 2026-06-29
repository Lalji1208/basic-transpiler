#include <stdio.h>
#include <stdlib.h>

static void runtime_error(int line, const char *message) {
    fprintf(stderr, "Runtime error at line %d: %s\n", line, message);
    exit(1);
}

int main() {
    int A = 0;
    int A_defined = 0;
    
    line10:
    A = 5;
    A_defined = 1;
    line20:
    printf("%d\n", ((0 == 0) ? (runtime_error(20, "Division by zero"), 0) : (((A_defined) ? A : (runtime_error(20, "Undefined variable 'A'"), 0)) / 0)));
    
    return 0;
}
