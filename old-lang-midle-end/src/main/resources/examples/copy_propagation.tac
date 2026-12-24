        call main, 0
        function main:
L1:     a = 0
L3:     b = 0
L4:     c = 0
L5:     iffalse b == 0 goto L6
L7:     a = a + 5
L6:     a = a + 10
L8:     b = a + 10
L9:     c = a + 10
L10:    a = a + b
L11:    iffalse a >= 10 goto L2
L12:    a = a + 20
L2:     return
        end main
