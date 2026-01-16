$(document).ready(function (){
	var csrfToken = $("meta[name='_csrf']").attr("content");
	$.ajaxPrefilter(function(options, originalOptions, jqXHR){
		if (options['type'].toLowerCase() === "post") {
			jqXHR.setRequestHeader('X-CSRF-TOKEN', csrfToken);
		}
	});
	
	dashboard();
	
	setInterval(function(){ 
		dashboard();
	}, 3000);
	
	 var windowWidth = $(window).width();
    $('.left-content, .right-content').css('height', (windowWidth > 1800 ? "100%" : "138%") );
    $('.content-wrapper').css('overflow-y', (windowWidth > 1800 ?  "hidden": "auto") );

    $(window).resize(function(){ // 창 크기 변경 시 재계산
    	$('.left-content, .right-content').css('height', ($(window).width() > 1800 ? "100%" : "138%") );
    	$('.content-wrapper').css('overflow-y', ($(window).width() > 1800 ?  "hidden": "auto") );
    });
});

var duration = 1000;

function realTimeLineChart() {
	var margin = {top: 15, right: 20, bottom: 20, left: 40},
		width = 765,
		height = 240,
		color = ["#af32b0", "#377a1a"];
	var standard2 = 0;

		function chart(selection) {
			selection.each(function(data) {
				data = ["tcp", "udp"].map(function(c) {
					return {
						label: c,
						values: data.map(function(d) {
	    	            	return {time: +d.time, value: d[c]};
	    	          	})
	    	        };
				});

				var t = d3.transition().duration(duration).ease(d3.easeLinear),
					x = d3.scaleTime().rangeRound([0, width-margin.left-margin.right]),
					y = d3.scaleLinear().rangeRound([height-margin.top-margin.bottom, 0]),
					z = d3.scaleOrdinal(color);
					
				//기준 값 계산
				var temp = data[0].values[data[0].values.length-1].value;
				var temp2 = data[1].values[data[1].values.length-1].value;
				standard = temp > temp2 ? temp : temp2;
				standard2 = standard2 > standard ? standard2 : standard;

				//그래프 누적 5분
				var xMin = d3.min(data, function(c) { return d3.min(c.values, function(d) { return d.time; })});
				var xMax = new Date(new Date(d3.max(data, function(c) {
					return d3.max(c.values, function(d) { return d.time; })
				})).getTime() - (duration*2));

				x.domain([xMin, xMax]);
				y.domain([
					d3.min(data, function(c) { return d3.min(c.values, function(d) { return d.value; })}),
					Number(standard2)+5
				]);
				z.domain(data.map(function(c) { return c.label; }));

				var line = d3.line()
					.curve(d3.curveBasis)
					.x(function(d) { return x(d.time); })
					.y(function(d) { return y(d.value); });

				var svg = d3.select(this).selectAll("svg").data([data]);
				var gEnter = svg.enter().append("svg").append("g");
    	      
				gEnter.append("g").attr("class", "axis x");
				gEnter.append("g").attr("class", "axis y");
				gEnter.append("defs").append("clipPath")
					.attr("id", "clip")
					.append("rect")
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.bottom);
				gEnter.append("g")
					.attr("class", "lines")
					.attr("clip-path", "url(#clip)")
					.selectAll(".data").data(data).enter()
					.append("path")
					.attr("class", "data");

				var legendEnter = gEnter.append("g")
					.attr("class", "legend")
					.attr("transform", "translate(" + (width/3) + ",-10)");
				legendEnter.append("rect")
					.attr("width", 142).attr("height", 30)
					.attr("fill", "#e6e0d0")
					.attr("fill-opacity", 0.8);
				legendEnter.selectAll("text")
					.data(data).enter()
					.append("text")
					.attr("y", 20)
					.attr("x", function(d, i) { return (i*65) + 12; })
					.attr("fill", function(d) { return z(d.label); });

				var svg = selection.select("svg");
				svg.attr('width', width).attr('height', height);
				var g = svg.select("g").attr("transform", "translate(" + margin.left + "," + margin.top + ")");
				var formatAsPercentage = d3.format(",d");
				
				g.select("g.axis.x")
					.attr("transform", "translate(0," + (height-margin.bottom-margin.top) + ")")
					.transition(t)
					.call(d3.axisBottom(x).ticks(5)); //가로 축 분할
				g.select("g.axis.y")
					//.transition(t)
					.attr("class", "axis y")
					.call(d3.axisLeft(y).ticks(4, null));
					//.attr('transform','translate(0,0)');
				g.select("g.axis.y path.domain").remove();
				g.selectAll("g.axis.y .tick line") //그래프 배경 라인
					.attr("x2", width-margin.left-margin.right)
		          	.attr("stroke-opacity", 0.1);
				g.select("defs clipPath rect")
					.transition(t)
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.right);
				g.selectAll("g path.data")
					.data(data)
					.style("stroke", function(d) { return z(d.label); })
					.style("stroke-width", 1)
					.style("fill", "none")
					.transition()
					.duration(duration)
					.ease(d3.easeLinear)
					.on("start", tick);
				g.selectAll("g .legend text")
					.data(data)
					.text(function(d) {
						return d.label.toUpperCase() + ": " + addComma((d.values[d.values.length-1].value));
    	        	});

				function tick() {
					d3.select(this)
						.attr("d", function(d) { return line(d.values); })
						.attr("transform", null);

	    	        var xMinLess = new Date(new Date(xMin).getTime() - duration);
	    	        d3.active(this)
	    	        	.attr("transform", "translate(" + x(xMinLess) + ",0)")
	    	        	.transition()
	    	            .on("start", tick);
				}
		});
	}

	chart.margin = function(_) {
		if (!arguments.length) return margin;
		margin = _;
		return chart;
	};

	chart.width = function(_) {
		if (!arguments.length) return width;
		width = _;
		return chart;
	};

	chart.height = function(_) {
		if (!arguments.length) return height;
		height = _;
		return chart;
	};

	chart.color = function(_) {
		if (!arguments.length) return color;
		color = _;
		return chart;
	};

	chart.duration = function(_) {
		if (!arguments.length) return duration;
		duration = _;
		return chart;
	};

	return chart;
}

function realTimeLineChart2() {
	var margin = {top: 10, right: 20, bottom: 20, left: 40},
		width = 500,
		height = 130,
		color = ["#f08435", "#7f4d28"];

		function cpuChart(selection) {
			selection.each(function(data) {
				data = ["cdsCpu", "naCpu"].map(function(c) {
					return {
						label: c,
						values: data.map(function(d) {
	    	            	return {time: +d.time, value: d[c]};
	    	          	})
	    	        };
				});

				var t = d3.transition().duration(duration).ease(d3.easeLinear),
					x = d3.scaleTime().rangeRound([0, width-margin.left-margin.right]),
					y = d3.scaleLinear().rangeRound([height-margin.top-margin.bottom, 0]),
					z = d3.scaleOrdinal(color);

				var xMin = d3.min(data, function(c) { return d3.min(c.values, function(d) { return d.time; })});
				var xMax = new Date(new Date(d3.max(data, function(c) {
					return d3.max(c.values, function(d) { return d.time; })
				})).getTime() - (duration*2));

				x.domain([xMin, xMax]);
				y.domain([0, 100]);
				z.domain(data.map(function(c) { return c.label; }));

				var line = d3.line()
					.curve(d3.curveBasis)
					.x(function(d) { return x(d.time); })
					.y(function(d) { return y(d.value); });

				var svg = d3.select(this).selectAll("svg").data([data]);
				var gEnter = svg.enter().append("svg").append("g");
    	      
				gEnter.append("g").attr("class", "axis x");
				gEnter.append("g").attr("class", "axis y");
				gEnter.append("defs").append("clipPath")
					.attr("id", "clip")
					.append("rect")
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.bottom);
				gEnter.append("g")
					.attr("class", "lines")
					.attr("clip-path", "url(#clip)")
					.selectAll(".data").data(data).enter()
					.append("path")
					.attr("class", "data");

				var svg = selection.select("svg");
				svg.attr('width', width).attr('height', height);
				var g = svg.select("g").attr("transform", "translate(" + margin.left + "," + margin.top + ")");

				g.select("g.axis.x")
					.attr("transform", "translate(0," + (height-margin.bottom-margin.top) + ")")
					.transition(t)
					.attr("stroke-opacity", 0.8)
					.call(d3.axisBottom(x).ticks(3)); //가로 축 분할
				g.select("g.axis.y")
					//.transition(t)
					.attr("class", "axis y")
					//.call(d3.axisLeft(y))
					.call(d3.axisLeft(y).ticks(5))
					.attr('transform','translate(0,0)');
				g.select("defs clipPath rect")
					.transition(t)
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.right);
				g.select("g.axis.y path.domain").remove();
				g.selectAll("g.axis.y .tick line")
					.attr("x2", width-margin.left-margin.right)
		          	.attr("stroke-opacity", 0.1);
		        g.selectAll("g.axis.y .tick text").append("tspan").text("%");
		        g.select("defs clipPath rect")
					.transition(t)
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.right);
				g.selectAll("g path.data")
					.data(data)
					.style("stroke", function(d) { return z(d.label); })
					.style("stroke-width", 1)
					.style("fill", "none")
					.transition()
					.duration(duration)
					.ease(d3.easeLinear)
					.on("start", tick);
				g.selectAll("g .legend text")
					.data(data)
					.text(function(d) {
						return d.label.toUpperCase() + ": " + d.values[d.values.length-1].value;
    	        	});

				function tick() {
					d3.select(this)
						.attr("d", function(d) { return line(d.values); })
						.attr("transform", null);

	    	        var xMinLess = new Date(new Date(xMin).getTime() - duration);
	    	        d3.active(this)
	    	        	.attr("transform", "translate(" + x(xMinLess) + ",0)")
	    	        	.transition()
	    	            .on("start", tick);
				}
		});
	}
	
	cpuChart.margin = function(_) {
		if (!arguments.length) return margin;
		margin = _;
		return cpuChart;
	};

	cpuChart.width = function(_) {
		if (!arguments.length) return width;
		width = _;
		return cpuChart;
	};

	cpuChart.height = function(_) {
		if (!arguments.length) return height;
		height = _;
		return cpuChart;
	};

	cpuChart.color = function(_) {
		if (!arguments.length) return color;
		color = _;
		return cpuChart;
	};

	cpuChart.duration = function(_) {
		if (!arguments.length) return duration;
		duration = _;
		return cpuChart;
	};

	return cpuChart;
}

function realTimeLineChart3() {
	var margin = {top: 10, right: 20, bottom: 20, left: 40},
		width = 500,
		height = 130,
		color = ["#f08435", "#7f4d28"];

		function memChart(selection) {
			selection.each(function(data) {
				data = ["cdsMemory", "naMemory"].map(function(c) {
					return {
						label: c,
						values: data.map(function(d) {
	    	            	return {time: +d.time, value: d[c]};
	    	          	})
	    	        };
				});
				
				var t = d3.transition().duration(duration).ease(d3.easeLinear),
					x = d3.scaleTime().rangeRound([0, width-margin.left-margin.right]),
					y = d3.scaleLinear().rangeRound([height-margin.top-margin.bottom, 0]),
					z = d3.scaleOrdinal(color);

				var xMin = d3.min(data, function(c) { return d3.min(c.values, function(d) { return d.time; })});
				var xMax = new Date(new Date(d3.max(data, function(c) {
					return d3.max(c.values, function(d) { return d.time; })
				})).getTime() - (duration*2));
				
				x.domain([xMin, xMax]);
				y.domain([0, 100]);
				z.domain(data.map(function(c) { return c.label; }));

				var line = d3.line()
					.curve(d3.curveBasis)
					.x(function(d) { return x(d.time); })
					.y(function(d) { return y(d.value); });

				var svg = d3.select(this).selectAll("svg").data([data]);
				var gEnter = svg.enter().append("svg").append("g");
    	      
				gEnter.append("g").attr("class", "axis x");
				gEnter.append("g").attr("class", "axis y");
				gEnter.append("defs").append("clipPath")
					.attr("id", "clip")
					.append("rect")
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.bottom);
				gEnter.append("g")
					.attr("class", "lines")
					.attr("clip-path", "url(#clip)")
					.selectAll(".data").data(data).enter()
					.append("path")
					.attr("class", "data");

				var svg = selection.select("svg");
				svg.attr('width', width).attr('height', height);
				var g = svg.select("g").attr("transform", "translate(" + margin.left + "," + margin.top + ")");

				g.select("g.axis.x")
					.attr("transform", "translate(0," + (height-margin.bottom-margin.top) + ")")
					.transition(t)
					.attr("stroke-opacity", 0.8)
					.call(d3.axisBottom(x).ticks(3)); //가로 축 분할
				g.select("g.axis.y")
					//.transition(t)
					.attr("class", "axis y")
					//.call(d3.axisLeft(y))
					.call(d3.axisLeft(y).ticks(5))
					.attr('transform','translate(0,0)');
				g.select("defs clipPath rect")
					.transition(t)
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.right);
				g.select("g.axis.y path.domain").remove();
				g.selectAll("g.axis.y .tick line")
					.attr("x2", width-margin.left-margin.right)
		          	.attr("stroke-opacity", 0.1);
		        g.selectAll("g.axis.y .tick text").append("tspan").text("%");
				g.select("defs clipPath rect")
					.transition(t)
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.right);
				g.selectAll("g path.data")
					.data(data)
					.style("stroke", function(d) { return z(d.label); })
					.style("stroke-width", 1)
					.style("fill", "none")
					.transition()
					.duration(duration)
					.ease(d3.easeLinear)
					.on("start", tick);
				g.selectAll("g .legend text")
					.data(data)
					.text(function(d) {
						return d.label.toUpperCase() + ": " + d.values[d.values.length-1].value;
    	        	});

				function tick() {
					d3.select(this)
						.attr("d", function(d) { return line(d.values); })
						.attr("transform", null);

	    	        var xMinLess = new Date(new Date(xMin).getTime() - duration);
	    	        d3.active(this)
	    	        	.attr("transform", "translate(" + x(xMinLess) + ",0)")
	    	        	.transition()
	    	            .on("start", tick);
				}
		});
	}
	
	memChart.margin = function(_) {
		if (!arguments.length) return margin;
		margin = _;
		return memChart;
	};

	memChart.width = function(_) {
		if (!arguments.length) return width;
		width = _;
		return memChart;
	};

	memChart.height = function(_) {
		if (!arguments.length) return height;
		height = _;
		return memChart;
	};

	memChart.color = function(_) {
		if (!arguments.length) return color;
		color = _;
		return memChart;
	};

	memChart.duration = function(_) {
		if (!arguments.length) return duration;
		duration = _;
		return memChart;
	};

	return memChart;
}

function realTimePieChart() {
	var color = ["#f08435", "#baae9e"];
	var color2 = ["#7f4d28", "#baae9e"];
	const svgDimensions = {
	        width: 100,
	        height: 100,
	        width2: 74,
	        height2: 74
	};
	const radius = Math.min(svgDimensions.width, svgDimensions.height) / 2;
	const radius2 = Math.min(svgDimensions.width2, svgDimensions.height2) / 2;

	function diskChart(selection) {
		const svgtest = d3.select("#diskChart svg").remove();
        d3.select("#diskChart2 svg").remove();
        
		selection.each(function(data) {
			data = ["cdsDisk", "naDisk"].map(function(c) {
				return {
					label: c,
					values: data.map(function(d) {
    	            	return {value: d[c]};
    	          	})
    	        };
			});
		
			data2 = [data[1].values[0].value, 100-(data[1].values[0].value)];
			data = [data[0].values[0].value, 100-(data[0].values[0].value)];
			
			//cds
	      	const svg = d3.select("#diskChart")
	      		.append("svg")
	        	.attr("width", svgDimensions.width)
	        	.attr("height", svgDimensions.height);
	        const g = svg.append("g")
		        .attr("transform",`translate(${svgDimensions.width / 2}, ${svgDimensions.height / 2})`);
			const pie = d3.pie().sort(null);
			const arc = d3.arc().innerRadius(42).outerRadius(radius);
			const arcs = g.selectAll("arc")
				.data(pie(data))
				.enter()
				.append("g")
				.attr("class", "arc");
			arcs.append("path")
	        	.attr("fill", (d, i) => color[i])
	        	.attr("d", arc);
			
			//na
			const svg2 = d3.select("#diskChart2")
	      		.append("svg")
	        	.attr("width", svgDimensions.width2)
	        	.attr("height", svgDimensions.height2);
			const g2 = svg2.append("g")
				.attr("transform",`translate(${svgDimensions.width2 / 2}, ${svgDimensions.height2 / 2})`);
			const pie2 = d3.pie().sort(null);
			const arc2 = d3.arc().innerRadius(29).outerRadius(radius2);
			const arcs2 = g2.selectAll("arc")
				.data(pie2(data2))
				.enter()
				.append("g")
				.attr("class", "arc");
			arcs2.append("path")
	        	.attr("fill", (d, i) => color2[i])
	        	.attr("d", arc2);
	        	
	        $(".inDiskTextDiv > .cdsDisk").text(data[0]+"%");
	        $(".inDiskTextDiv > .naDisk").text(data2[0]+"%");
        });
	}
	
	return diskChart;
}

function realTimePieChart2() {
	var color = ["#f08435", "#baae9e"];
	var color2 = ["#7f4d28", "#baae9e"];
	const svgDimensions = {
	        width: 100,
	        height: 100,
	        width2: 74,
	        height2: 74
	};
	const radius = Math.min(svgDimensions.width, svgDimensions.height) / 2;
	const radius2 = Math.min(svgDimensions.width2, svgDimensions.height2) / 2;

	function diskChart(selection) {
		const svgtest = d3.select("#logChart svg").remove();
        d3.select("#logChart2 svg").remove();
        
		selection.each(function(data) {
			data = ["cdsElastic", "naElastic"].map(function(c) {
				return {
					label: c,
					values: data.map(function(d) {
    	            	return {value: d[c]};
    	          	})
    	        };
			});
			
			data2 = [data[1].values[0].value, 100-(data[1].values[0].value)];
			data = [data[0].values[0].value, 100-(data[0].values[0].value)];
			
			//cds
	      	const svg = d3.select("#logChart")
	      		.append("svg")
	        	.attr("width", svgDimensions.width)
	        	.attr("height", svgDimensions.height);
	        const g = svg.append("g")
		        .attr("transform",`translate(${svgDimensions.width / 2}, ${svgDimensions.height / 2})`);
			const pie = d3.pie().sort(null);
			const arc = d3.arc().innerRadius(42).outerRadius(radius);
			const arcs = g.selectAll("arc")
				.data(pie(data))
				.enter()
				.append("g")
				.attr("class", "arc");
			arcs.append("path")
	        	.attr("fill", (d, i) => color[i])
	        	.attr("d", arc);
			
			//na
			const svg2 = d3.select("#logChart2")
	      		.append("svg")
	        	.attr("width", svgDimensions.width2)
	        	.attr("height", svgDimensions.height2);
			const g2 = svg2.append("g")
				.attr("transform",`translate(${svgDimensions.width2 / 2}, ${svgDimensions.height2 / 2})`);
			const pie2 = d3.pie().sort(null);
			const arc2 = d3.arc().innerRadius(29).outerRadius(radius2);
			const arcs2 = g2.selectAll("arc")
				.data(pie2(data2))
				.enter()
				.append("g")
				.attr("class", "arc");
			arcs2.append("path")
	        	.attr("fill", (d, i) => color2[i])
	        	.attr("d", arc2);
	        	
	        $(".logTextDiv > .cdsLog").text(data[0]+"%");
	        $(".logTextDiv > .naLog").text(data2[0]+"%");
        });
	}
	
	return diskChart;
}

function realTimeLineOutChart() {
	var margin = {top: 15, right: 20, bottom: 20, left: 40},
		width = 765,
		height = 240,
		color = ["#af32b0", "#377a1a"];
	var standard2 = 0;

		function outChart(selection) {
			selection.each(function(data) {
				data = ["tcp", "udp"].map(function(c) {
					return {
						label: c,
						values: data.map(function(d) {
	    	            	return {time: +d.time, value: d[c]};
	    	          	})
	    	        };
				});

				var t = d3.transition().duration(duration).ease(d3.easeLinear),
					x = d3.scaleTime().rangeRound([0, width-margin.left-margin.right]),
					y = d3.scaleLinear().rangeRound([height-margin.top-margin.bottom, 0]),
					z = d3.scaleOrdinal(color);

				/*
				//그래프 누적 5분
				var xMin = d3.min(data, function(c) { return d3.min(c.values, function(d) { return d.time; })});
				var xMax = new Date(new Date(d3.max(data, function(c) {
					return d3.max(c.values, function(d) { return d.time; })
				})).getTime() - (duration*2));

				x.domain([xMin, xMax]);
				y.domain([
					d3.min(data, function(c) { return d3.min(c.values, function(d) { return d.value; })}),
					d3.max(data, function(c) { return d3.max(c.values, function(d) { return d.value; })})
				]);
				z.domain(data.map(function(c) { return c.label; })); */
				
				//기준 값 계산
				var temp = data[0].values[data[0].values.length-1].value;
				var temp2 = data[1].values[data[1].values.length-1].value;
				standard = temp > temp2 ? temp : temp2;
				standard2 = standard2 > standard ? standard2 : standard;
				
				//그래프 누적 5분
				var xMin = d3.min(data, function(c) { return d3.min(c.values, function(d) { return d.time; })});
				var xMax = new Date(new Date(d3.max(data, function(c) {
					return d3.max(c.values, function(d) { return d.time; })
				})).getTime() - (duration*2));

				x.domain([xMin, xMax]);
				y.domain([
					d3.min(data, function(c) { return d3.min(c.values, function(d) { return d.value; })}),
					Number(standard2)+5
				]);
				z.domain(data.map(function(c) { return c.label; }));

				var line = d3.line()
					.curve(d3.curveBasis)
					.x(function(d) { return x(d.time); })
					.y(function(d) { return y(d.value); });

				var svg = d3.select(this).selectAll("svg").data([data]);
				var gEnter = svg.enter().append("svg").append("g");
    	      
				gEnter.append("g").attr("class", "axis x");
				gEnter.append("g").attr("class", "axis y");
				gEnter.append("defs").append("clipPath")
					.attr("id", "clip")
					.append("rect")
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.bottom);
				gEnter.append("g")
					.attr("class", "lines")
					.attr("clip-path", "url(#clip)")
					.selectAll(".data").data(data).enter()
					.append("path")
					.attr("class", "data");

				var legendEnter = gEnter.append("g")
					.attr("class", "legend")
					.attr("transform", "translate(" + (width/3) + ",-10)");
				legendEnter.append("rect")
					.attr("width", 142).attr("height", 30)
					.attr("fill", "#d7e2e5")
					.attr("fill-opacity", 0.8);
				legendEnter.selectAll("text")
					.data(data).enter()
					.append("text")
					.attr("y", 20)
					.attr("x", function(d, i) { return (i*65) + 12; })
					.attr("fill", function(d) { return z(d.label); });

				var svg = selection.select("svg");
				svg.attr('width', width).attr('height', height);
				var g = svg.select("g").attr("transform", "translate(" + margin.left + "," + margin.top + ")");
				var formatAsPercentage = d3.format(",d");

				g.select("g.axis.x")
					.attr("transform", "translate(0," + (height-margin.bottom-margin.top) + ")")
					.transition(t)
					.call(d3.axisBottom(x).ticks(5)); //가로 축 분할
				g.select("g.axis.y")
					//.transition(t)
					.attr("class", "axis y")
					.call(d3.axisLeft(y).ticks(height/40));
					//.attr('transform','translate(0,0)');
				g.select("g.axis.y path.domain").remove();
				g.selectAll("g.axis.y .tick line")
					.attr("x2", width-margin.left-margin.right)
		          	.attr("stroke-opacity", 0.1);
				g.select("defs clipPath rect")
					.transition(t)
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.right);
				g.selectAll("g path.data")
					.data(data)
					.style("stroke", function(d) { return z(d.label); })
					.style("stroke-width", 1)
					.style("fill", "none")
					.transition()
					.duration(duration)
					.ease(d3.easeLinear)
					.on("start", tick);
				g.selectAll("g .legend text")
					.data(data)
					.text(function(d) {
						return d.label.toUpperCase() + ": " + addComma(d.values[d.values.length-1].value);
    	        	});

				function tick() {
					d3.select(this)
						.attr("d", function(d) { return line(d.values); })
						.attr("transform", null);

	    	        var xMinLess = new Date(new Date(xMin).getTime() - duration);
	    	        d3.active(this)
	    	        	.attr("transform", "translate(" + x(xMinLess) + ",0)")
	    	        	.transition()
	    	            .on("start", tick);
				}
		});
	}

	outChart.margin = function(_) {
		if (!arguments.length) return margin;
		margin = _;
		return outChart;
	};

	outChart.width = function(_) {
		if (!arguments.length) return width;
		width = _;
		return outChart;
	};

	outChart.height = function(_) {
		if (!arguments.length) return height;
		height = _;
		return outChart;
	};

	outChart.color = function(_) {
		if (!arguments.length) return color;
		color = _;
		return outChart;
	};

	outChart.duration = function(_) {
		if (!arguments.length) return duration;
		duration = _;
		return outChart;
	};

	return outChart;
}

function realTimeLineOutChart2(naPairmode) {
	var margin = {top: 10, right: 20, bottom: 20, left: 40},
		width = 500,
		height = 130,
		color = ["#f08435", "#7f4d28"];

		function outCpuChart(selection) {
			selection.each(function(data) {
				if(naPairmode > 0){
					data = ["outCdsCpu", "outNaCpu"].map(function(c) {
						return {
							label: c,
							values: data.map(function(d) {
		    	            	return {time: +d.time, value: d[c]};
		    	          	})
		    	        };
					});					
				} else {
					data = ["outCdsCpu"].map(function(c) {
						return {
							label: c,
							values: data.map(function(d) {
		    	            	return {time: +d.time, value: d[c]};
		    	          	})
		    	        };
					});
				}

				var t = d3.transition().duration(duration).ease(d3.easeLinear),
					x = d3.scaleTime().rangeRound([0, width-margin.left-margin.right]),
					y = d3.scaleLinear().rangeRound([height-margin.top-margin.bottom, 0]),
					z = d3.scaleOrdinal(color);

				var xMin = d3.min(data, function(c) { return d3.min(c.values, function(d) { return d.time; })});
				var xMax = new Date(new Date(d3.max(data, function(c) {
					return d3.max(c.values, function(d) { return d.time; })
				})).getTime() - (duration*2));

				x.domain([xMin, xMax]);
				y.domain([0, 100]);
				z.domain(data.map(function(c) { return c.label; }));

				var line = d3.line()
					.curve(d3.curveBasis)
					.x(function(d) { return x(d.time); })
					.y(function(d) { return y(d.value); });

				var svg = d3.select(this).selectAll("svg").data([data]);
				var gEnter = svg.enter().append("svg").append("g");
    	      
				gEnter.append("g").attr("class", "axis x");
				gEnter.append("g").attr("class", "axis y");
				gEnter.append("defs").append("clipPath")
					.attr("id", "clip")
					.append("rect")
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.bottom);
				gEnter.append("g")
					.attr("class", "lines")
					.attr("clip-path", "url(#clip)")
					.selectAll(".data").data(data).enter()
					.append("path")
					.attr("class", "data");

				var svg = selection.select("svg");
				svg.attr('width', width).attr('height', height);
				var g = svg.select("g").attr("transform", "translate(" + margin.left + "," + margin.top + ")");

				g.select("g.axis.x")
					.attr("transform", "translate(0," + (height-margin.bottom-margin.top) + ")")
					.transition(t)
					.attr("stroke-opacity", 0.8)
					.call(d3.axisBottom(x).ticks(3)); //가로 축 분할
				g.select("g.axis.y")
					//.transition(t)
					.attr("class", "axis y")
					//.call(d3.axisLeft(y))
					.call(d3.axisLeft(y).ticks(5))
					.attr('transform','translate(0,0)');
				g.select("g.axis.y path.domain").remove();
				g.selectAll("g.axis.y .tick line")
					.attr("x2", width-margin.left-margin.right)
		          	.attr("stroke-opacity", 0.1);
		        g.selectAll("g.axis.y .tick text").append("tspan").text("%");
				g.select("defs clipPath rect")
					.transition(t)
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.right);
				g.selectAll("g path.data")
					.data(data)
					.style("stroke", function(d) { return z(d.label); })
					.style("stroke-width", 1)
					.style("fill", "none")
					.transition()
					.duration(duration)
					.ease(d3.easeLinear)
					.on("start", tick);
				g.selectAll("g .legend text")
					.data(data)
					.text(function(d) {
						return d.label.toUpperCase() + ": " + d.values[d.values.length-1].value;
    	        	});

				function tick() {
					d3.select(this)
						.attr("d", function(d) { return line(d.values); })
						.attr("transform", null);

	    	        var xMinLess = new Date(new Date(xMin).getTime() - duration);
	    	        d3.active(this)
	    	        	.attr("transform", "translate(" + x(xMinLess) + ",0)")
	    	        	.transition()
	    	            .on("start", tick);
				}
		});
	}
	
	outCpuChart.margin = function(_) {
		if (!arguments.length) return margin;
		margin = _;
		return outCpuChart;
	};

	outCpuChart.width = function(_) {
		if (!arguments.length) return width;
		width = _;
		return outCpuChart;
	};

	outCpuChart.height = function(_) {
		if (!arguments.length) return height;
		height = _;
		return outCpuChart;
	};

	outCpuChart.color = function(_) {
		if (!arguments.length) return color;
		color = _;
		return outCpuChart;
	};

	outCpuChart.duration = function(_) {
		if (!arguments.length) return duration;
		duration = _;
		return outCpuChart;
	};

	return outCpuChart;
}

function realTimeLineOutChart3(naPairmode) {
	var margin = {top: 10, right: 20, bottom: 20, left: 40},
		width = 500,
		height = 130,
		color = ["#f08435", "#7f4d28"];

		function outMemChart(selection) {
			selection.each(function(data) {
				if(naPairmode > 0) {
					data = ["outCdsMemory", "outNaMemory"].map(function(c) {
						return {
							label: c,
							values: data.map(function(d) {
		    	            	return {time: +d.time, value: d[c]};
		    	          	})
		    	        };
					});
				} else {
					data = ["outCdsMemory"].map(function(c) {
						return {
							label: c,
							values: data.map(function(d) {
		    	            	return {time: +d.time, value: d[c]};
		    	          	})
		    	        };
					});
				}
				
				var t = d3.transition().duration(duration).ease(d3.easeLinear),
					x = d3.scaleTime().rangeRound([0, width-margin.left-margin.right]),
					y = d3.scaleLinear().rangeRound([height-margin.top-margin.bottom, 0]),
					z = d3.scaleOrdinal(color);
					
				var xMin = d3.min(data, function(c) { return d3.min(c.values, function(d) { return d.time; })});
				var xMax = new Date(new Date(d3.max(data, function(c) {
					return d3.max(c.values, function(d) { return d.time; })
				})).getTime() - (duration*2));
				
				x.domain([xMin, xMax]);
				y.domain([0, 100]);
				z.domain(data.map(function(c) { return c.label; }));

				var line = d3.line()
					.curve(d3.curveBasis)
					.x(function(d) { return x(d.time); })
					.y(function(d) { return y(d.value); });
					
				var svg = d3.select(this).selectAll("svg").data([data]);
				var gEnter = svg.enter().append("svg").append("g");
    	      
				gEnter.append("g").attr("class", "axis x");
				gEnter.append("g").attr("class", "axis y");
				gEnter.append("defs").append("clipPath")
					.attr("id", "clip")
					.append("rect")
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.bottom);
				gEnter.append("g")
					.attr("class", "lines")
					.attr("clip-path", "url(#clip)")
					.selectAll(".data").data(data).enter()
					.append("path")
					.attr("class", "data");

				var svg = selection.select("svg");
				svg.attr('width', width).attr('height', height);
				var g = svg.select("g").attr("transform", "translate(" + margin.left + "," + margin.top + ")");
				
				g.select("g.axis.x")
					.attr("transform", "translate(0," + (height-margin.bottom-margin.top) + ")")
					.transition(t)
					.attr("stroke-opacity", 0.8)
					.call(d3.axisBottom(x).ticks(3)); //가로 축 분할
				g.select("g.axis.y")
					//.transition(t)
					.attr("class", "axis y")
					//.call(d3.axisLeft(y))
					.call(d3.axisLeft(y).ticks(5))
					.attr('transform','translate(0,0)');
				g.select("defs clipPath rect")
					.transition(t)
					.attr("width", width-margin.left-margin.right)
					.attr("height", height-margin.top-margin.right);
				g.select("g.axis.y path.domain").remove();
				g.selectAll("g.axis.y .tick line")
					.attr("x2", width-margin.left-margin.right)
		          	.attr("stroke-opacity", 0.1);
		        g.selectAll("g.axis.y .tick text").append("tspan").text("%");
				g.selectAll("g path.data")
					.data(data)
					.style("stroke", function(d) { return z(d.label); })
					.style("stroke-width", 1)
					.style("fill", "none")
					.transition()
					.duration(duration)
					.ease(d3.easeLinear)
					.on("start", tick);
				g.selectAll("g .legend text")
					.data(data)
					.text(function(d) {
						return d.label.toUpperCase() + ": " + d.values[d.values.length-1].value;
    	        	});

				function tick() {
					d3.select(this)
						.attr("d", function(d) { return line(d.values); })
						.attr("transform", null);

	    	        var xMinLess = new Date(new Date(xMin).getTime() - duration);
	    	        d3.active(this)
	    	        	.attr("transform", "translate(" + x(xMinLess) + ",0)")
	    	        	.transition()
	    	            .on("start", tick);
				}
		});
	}
	
	outMemChart.margin = function(_) {
		if (!arguments.length) return margin;
		margin = _;
		return outMemChart;
	};

	outMemChart.width = function(_) {
		if (!arguments.length) return width;
		width = _;
		return outMemChart;
	};

	outMemChart.height = function(_) {
		if (!arguments.length) return height;
		height = _;
		return outMemChart;
	};

	outMemChart.color = function(_) {
		if (!arguments.length) return color;
		color = _;
		return outMemChart;
	};

	outMemChart.duration = function(_) {
		if (!arguments.length) return duration;
		duration = _;
		return outMemChart;
	};

	return outMemChart;
}

function realTimePieOutChart(naPairmode) {
	var color = ["#f08435", "#baae9e"];
	var color2 = ["#7f4d28", "#baae9e"];
	const svgDimensions = {
	        width: 100,
	        height: 100,
	        width2: 74,
	        height2: 74
	};
	const radius = Math.min(svgDimensions.width, svgDimensions.height) / 2;
	const radius2 = Math.min(svgDimensions.width2, svgDimensions.height2) / 2;

	function outDiskChart(selection) {
		const svgtest = d3.select("#outDiskChart svg").remove();
		
		if(naPairmode > 0) {
			d3.select("#outDiskChart2 svg").remove();
			
			selection.each(function(data) {
				data = ["outCdsDisk", "outNaDisk"].map(function(c) {
					return {
						label: c,
						values: data.map(function(d) {
	    	            	return {value: d[c]};
	    	          	})
	    	        };
				});
			
				data2 = [data[1].values[0].value, 100-(data[1].values[0].value)];
				data = [data[0].values[0].value, 100-(data[0].values[0].value)];
				
				//cds
		      	const svg = d3.select("#outDiskChart")
		      		.append("svg")
		        	.attr("width", svgDimensions.width)
		        	.attr("height", svgDimensions.height);
		        const g = svg.append("g")
			        .attr("transform",`translate(${svgDimensions.width / 2}, ${svgDimensions.height / 2})`);
				const pie = d3.pie().sort(null);
				const arc = d3.arc().innerRadius(32).outerRadius(radius);
				const arcs = g.selectAll("arc")
					.data(pie(data))
					.enter()
					.append("g")
					.attr("class", "arc");
				arcs.append("path")
		        	.attr("fill", (d, i) => color[i])
		        	.attr("d", arc);
				
				//na
				const svg2 = d3.select("#outDiskChart2")
		      		.append("svg")
		        	.attr("width", svgDimensions.width2)
		        	.attr("height", svgDimensions.height2);
				const g2 = svg2.append("g")
					.attr("transform",`translate(${svgDimensions.width2 / 2}, ${svgDimensions.height2 / 2})`);
				const pie2 = d3.pie().sort(null);
				const arc2 = d3.arc().innerRadius(19).outerRadius(radius2);
				const arcs2 = g2.selectAll("arc")
					.data(pie2(data2))
					.enter()
					.append("g")
					.attr("class", "arc");
				arcs2.append("path")
		        	.attr("fill", (d, i) => color2[i])
		        	.attr("d", arc2);
		        	
		        $(".outDiskTextDiv > .cdsDisk").text(data[0]+"%");
		        $(".outDiskTextDiv > .naDisk").text(data2[0]+"%");
	        });	
		} else {
			selection.each(function(data) {
				data = ["outCdsDisk"].map(function(c) {
					return {
						label: c,
						values: data.map(function(d) {
	    	            	return {value: d[c]};
	    	          	})
	    	        };
				});
			
				data = [data[0].values[0].value, 100-(data[0].values[0].value)];
				
				//cds
		      	const svg = d3.select("#outDiskChart")
		      		.append("svg")
		        	.attr("width", svgDimensions.width)
		        	.attr("height", svgDimensions.height);
		        const g = svg.append("g")
			        .attr("transform",`translate(${svgDimensions.width / 2}, ${svgDimensions.height / 2})`);
				const pie = d3.pie().sort(null);
				const arc = d3.arc().innerRadius(42).outerRadius(radius);
				const arcs = g.selectAll("arc")
					.data(pie(data))
					.enter()
					.append("g")
					.attr("class", "arc");
				arcs.append("path")
		        	.attr("fill", (d, i) => color[i])
		        	.attr("d", arc);
		        	
		        $(".outDiskTextDiv > .cdsDisk").text(data[0]+"%");
		        $(".outDiskTextDiv > .naDisk").text("　");
	        });			
		}
	}
	
	return outDiskChart;
}

function dashboard(){
	var dataObj = {
		naPairmode: naPairmode
	}
	
	$.ajax({
		contentType: "application/json; charset=utf-8",
		url: "/getServerState",
		data: JSON.stringify(dataObj),
		type: "POST",
		cache: false,
		dataType: "json",
		error: function(e){
			console.log("getServerState err : "+e.responseText);
		},
		success: function(responseData) {
			//console.log(responseData);
			$(".cdsInResult > .states").empty();
			$(".cdsInIntegrityStatus > .states").empty();
			$(".naInResult > .states").empty();
			$(".naInIntegrityStatus > .states").empty();
			
			$(".cdsOutResult > .states").empty();
			$(".cdsOutIntegrityStatus > .states").empty();
			$(".naOutResult > .states").empty();
			$(".naOutIntegrityStatus > .states").empty();
			
			//cds
			var integrityData = responseData.integrity;
			var inResult = responseData.cdsInResult;
			var outIntegrityData = responseData.outIntegrity;
			var outResult = responseData.outResult;

			//na
			var naStatusData = responseData.inResult;
			var naIntegrityData = responseData.naIntegrity;
			var naOutIntegrityData = responseData.naOutIntegrity;
			var naOutResult = responseData.naOutResult;

			//elastic
			var connTotal = addComma(responseData.connTotal),
				connIp = addComma(responseData.connIp),
				connMac = addComma(responseData.connMac),
				connVirus = addComma(responseData.connVirus),
				connProtocol = addComma(responseData.connProtocol),
				connSocket = addComma(responseData.connSocket),
				connEtc = addComma(responseData.connEtc),
				outConnTotal = addComma(responseData.outConnTotal),
				outConnIp = addComma(responseData.outConnIp),
				outConnMac = addComma(responseData.outConnMac),
				outConnVirus = addComma(responseData.outConnVirus),
				outConnProtocol = addComma(responseData.outConnProtocol),
				outConnSocket = addComma(responseData.outConnSocket),
				outConnEtc = addComma(responseData.outConnEtc);
				
			$(".naHTime").text((responseData.naHTime == '' ? 'unknown' : responseData.naHTime));
			$(".cdsHTime").text(responseData.cdsHTime);
			$(".cdsNTime").text(responseData.cdsNTime);
			/* cds */
			if(inResult != "fail"){ //정상
				$(".cdsInResult > .states").append("<p class='state_cds'></p><p class='state_back'><span class='state_success'></span></p>");
			} else { //오류
				$(".cdsInResult > .states").append("<p class='state_cds'></p><p class='state_back'><span class='state_fail'></span></p>");
			}
			if(integrityData > 2){ //연결 오류
				$(".cdsInIntegrityStatus > .states").append("<p class='state_cds'></p><p class='state_back'><span class='state_warn'></span></p>");
			} else if (integrityData > 1){ //실패
				$(".cdsInIntegrityStatus > .states").append("<p class='state_cds'></p><p class='state_back'><span class='state_fail'></span></p>");
			} else { //성공
				$(".cdsInIntegrityStatus > .states").append("<p class='state_cds'></p><p class='state_back'><span class='state_success'></span></p>");
			}
			/* out */
			if(outResult != "fail"){ //정상
				$(".cdsOutResult > .states").append("<p class='state_cds'></p><p class='state_back'><span class='state_success'></span></p>");
			} else { //오류
				$(".cdsOutResult > .states").append("<p class='state_cds'></p><p class='state_back'><span class='state_fail'></span></p>");
			}
			if(outIntegrityData > 2){ //연결 오류
				$(".cdsOutIntegrityStatus > .states").append("<p class='state_cds'></p><p class='state_back'><span class='state_warn'></span></p>");
			} else if (outIntegrityData > 1){ //실패
				$(".cdsOutIntegrityStatus > .states").append("<p class='state_cds'></p><p class='state_back'><span class='state_fail'></span></p>");
			} else { //성공
				$(".cdsOutIntegrityStatus > .states").append("<p class='state_cds'></p><p class='state_back'><span class='state_success'></span></p>");
			}
			
			/* na */
			if(naStatusData != "fail"){ //정상
				$(".naInResult > .states").append("<p class='state_na'></p><p class='state_back'><span class='state_success'></span></p>");
			} else { //오류
				$(".naInResult > .states").append("<p class='state_na'></p><p class='state_back'><span class='state_fail'></span></p>");
			}
			if(naIntegrityData > 2){ //연결 오류
				$(".naInIntegrityStatus > .states").append("<p class='state_na'></p><p class='state_back'><span class='state_warn'></span></p>");
			} else if (naIntegrityData > 1){ //실패
				$(".naInIntegrityStatus > .states").append("<p class='state_na'></p><p class='state_back'><span class='state_fail'></span></p>");
			} else { //성공
				$(".naInIntegrityStatus > .states").append("<p class='state_na'></p><p class='state_back'><span class='state_success'></span></p>");
			}
			
			/* out */
			if(naPairmode > 0) {
				$(".outStatusTable > tbody > tr:nth-child(2)").show();
				$(".naNTime").text(responseData.naNTime);
				
				if(naOutResult != "fail"){ //정상
					$(".naOutResult > .states").append("<p class='state_na'></p><p class='state_back'><span class='state_success'></span></p>");
				} else { //오류
					$(".naOutResult > .states").append("<p class='state_na'></p><p class='state_back'><span class='state_fail'></span></p>");
				}
				if(naOutIntegrityData > 2){ //연결 오류
					$(".naOutIntegrityStatus > .states").append("<p class='state_na'></p><p class='state_back'><span class='state_warn'></span></p>");
				} else if (naOutIntegrityData > 1){ //실패
					$(".naOutIntegrityStatus > .states").append("<p class='state_na'></p><p class='state_back'><span class='state_fail'></span></p>");
				} else { //성공
					$(".naOutIntegrityStatus > .states").append("<p class='state_na'></p><p class='state_back'><span class='state_success'></span></p>");
				}
			} else {
				$(".outStatusTable > tbody > tr:nth-child(2)").hide();	
			}
			
			$(".connTotal").text(connTotal);
			$(".connIp").text(connIp);
			$(".connMac").text(connMac);
			$(".connVirus").text(connVirus);
			$(".connProtocol").text(connProtocol);
			$(".connSocket").text(connSocket);
			$(".connEtc").text(connEtc);
			
			$(".outConnTotal").text(outConnTotal);
			$(".outConnIp").text(outConnIp);
			$(".outConnMac").text(outConnMac);
			$(".outConnVirus").text(outConnVirus);
			$(".outConnProtocol").text(outConnProtocol);
			$(".outConnSocket").text(outConnSocket);
			$(".outConnEtc").text(outConnEtc);
		}
	});
}

function serviceRestartBtn(server) {
	$('input:checkbox[name=selectDashboardRestart]').prop("checked", false);
	
	if(server == 3 && naPairmode > 0) {
		$('label[for="selectRestartNa"]').show();
	} else if(server == 3) {
		$('label[for="selectRestartNa"]').hide();
	} else {
		$('label[for="selectRestartNa"]').show();
	}
	
	$("#modalServiceRestartType").val(server);
	$('#serviceRestartModal').modal('show');
}

//재기동 모달
function modalRestartBtn(){
	var server = Number($("#modalServiceRestartType").val());
	var chkValue = server;
	var msg = msgs.TX227+ " : ";
	
	if($('input:checkbox[name=selectDashboardRestart]:checked').length > 0){
		if($('input[id="selectRestartCds"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="selectRestartCds"]').val());
		}
		if($('input[id="selectRestartNa"]').is(":checked")) {
			chkValue += Number($('input:checkbox[id="selectRestartNa"]').val());
		}
		
		var dataObj = {
			server: chkValue,
			msg:msg
		}
		
		$.ajax({
			contentType: "application/json; charset=utf-8",
			url: "/serverRestart",
			type: "POST",
			cache: false,
			dataType: "json",
			data: JSON.stringify(dataObj),
			error: function(e){
				console.log("serverRestart err : "+e.responseText);
				alert(msgs.TX228+msgs.AL002);
			},
			success: function(responseData) {
				var result = responseData.result;
				if(result == "ok"){
					alert(msgs.TX228+msgs.AL001+" \n "+msgs.AL011);
					$("#serviceRestartModal").modal("hide");
				} else {
					alert(msgs.TX228+msgs.AL002+" Result >> "+result);
				} 
			}
		});
	}
}