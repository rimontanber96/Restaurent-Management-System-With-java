#!/bin/sh
# Builds RestaurantManagementSystem.jar (needs JDK 11+ and the MySQL driver jar inside lib/)
set -e
rm -rf out && mkdir out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
rm sources.txt
(cd out && for j in ../lib/*.jar; do jar xf "$j"; done)
jar cfe RestaurantManagementSystem.jar restaurant.Application -C out .
echo "Done: RestaurantManagementSystem.jar"
