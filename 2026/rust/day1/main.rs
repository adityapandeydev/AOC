use std::collections::HashMap;
use std::env;
use std::error::Error;
use std::fs::File;
use std::io::{BufRead, BufReader};

fn main() -> Result<(), Box<dyn Error>> {
    let path = env::args_os()
        .nth(1)
        .unwrap_or_else(|| "2026/input/day1.txt".into());
    let mut input = BufReader::new(File::open(path)?);
    let mut frequencies = HashMap::<i64, usize>::new();
    let mut line = String::new();
    let mut line_number = 0;
    while input.read_line(&mut line)? != 0 {
        line_number += 1;
        let text = line.trim();
        if !text.is_empty() {
            let number = text
                .parse::<i64>()
                .map_err(|_| format!("line {line_number}: invalid integer"))?;
            *frequencies.entry(number).or_default() += 1;
        }
        line.clear();
    }

    if frequencies.len() < 3 {
        return Err("expected at least three distinct numbers".into());
    }

    let mut top = [(0, 0); 3];
    for (number, count) in frequencies {
        for index in 0..top.len() {
            let (ranked_number, ranked_count) = top[index];
            if count > ranked_count || (count == ranked_count && number < ranked_number) {
                top[index..].rotate_right(1);
                top[index] = (number, count);
                break;
            }
        }
    }

    let [first, second, third] = top.map(|(number, _)| i128::from(number));
    let product = (first * second)
        .checked_mul(third)
        .and_then(|value| i64::try_from(value).ok())
        .ok_or("product is outside the signed 64-bit range")?;

    for (number, count) in top {
        println!("{number} ({count} occurrences)");
    }
    println!("Product = {product}");
    Ok(())
}
