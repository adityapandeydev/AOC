package main

import (
	"bufio"
	"fmt"
	"math/big"
	"os"
	"strconv"
	"strings"
)

type frequency struct {
	number int64
	count  int
}

func solve(path string) error {
	input, err := os.Open(path)
	if err != nil {
		return err
	}
	defer input.Close()

	frequencies := make(map[int64]int)
	scanner := bufio.NewScanner(input)
	for lineNumber := 1; scanner.Scan(); lineNumber++ {
		text := strings.TrimSpace(scanner.Text())
		if text == "" {
			continue
		}
		number, err := strconv.ParseInt(text, 10, 64)
		if err != nil {
			return fmt.Errorf("line %d: invalid integer", lineNumber)
		}
		frequencies[number]++
	}
	if err := scanner.Err(); err != nil {
		return err
	}
	if len(frequencies) < 3 {
		return fmt.Errorf("expected at least three distinct numbers")
	}

	var top [3]frequency
	for number, count := range frequencies {
		for index, ranked := range top {
			if count > ranked.count || (count == ranked.count && number < ranked.number) {
				copy(top[index+1:], top[index:])
				top[index] = frequency{number: number, count: count}
				break
			}
		}
	}

	product := big.NewInt(1)
	for _, ranked := range top {
		product.Mul(product, big.NewInt(ranked.number))
	}
	if !product.IsInt64() {
		return fmt.Errorf("product is outside the signed 64-bit range")
	}

	for _, ranked := range top {
		fmt.Printf("%d (%d occurrences)\n", ranked.number, ranked.count)
	}
	fmt.Printf("Product = %d\n", product.Int64())
	return nil
}

func main() {
	path := "2026/input/day1.txt"
	if len(os.Args) > 1 {
		path = os.Args[1]
	}
	if err := solve(path); err != nil {
		fmt.Fprintln(os.Stderr, err)
		os.Exit(1)
	}
}
