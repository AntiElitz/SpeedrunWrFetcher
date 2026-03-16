# World Record Summary Builder

A web tool that generates formatted world-record summaries from Speedrun.com that can be directly used in chatbots like **Nightbot** or in stream overlays.

The tool allows selecting multiple categories and automatically generates a summary string that stays within character limits and can be retrieved via a simple URL.

## Live Tool

Use the public instance here:

http://speedrun-wr-fetcher-alb-788989808.eu-north-1.elb.amazonaws.com

## What this tool does

Streamers often want to show multiple world records in chat commands such as:

```
!wr
```

However, chatbots like **Nightbot** have character limits and cannot dynamically fetch data from Speedrun.com.

This tool solves that by:

1. Selecting specific categories (e.g. Factorio Any%, 100%, Default Settings)
2. Generating a compact formatted summary
3. Providing a URL that bots can fetch

Example output:

```
Default Settings (2.x.x): 2:33:22 by seb351 | 100% (1.x.x): 4:12:54 by AntiElitz | See all: antielitz.de/lb
```

## Nightbot usage

Nightbot can fetch the summary automatically:

```
$(urlfetch http://speedrun-wr-fetcher-alb-788989808.eu-north-1.elb.amazonaws.com/...)
```

The tool ensures that the generated output stays within the **400 character limit supported by Nightbot**.

## Features

* select specific world record categories
* generate compact summaries
* configurable prefix and postfix
* optional aliases for category names
* character-limit aware formatting
* shareable URLs for bots and overlays

## Typical Use Cases

* Twitch commands showing multiple WRs
* Discord bot integrations
* Stream overlays
* Shareable WR summary links

## Tech Stack

* Java
* Spring Boot
* Maven
* Docker
* AWS ECS (Fargate)
* AWS Application Load Balancer
* Speedrun.com API
