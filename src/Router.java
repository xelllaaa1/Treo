import java.util.*;

public class Router
{
    static HashMap<String, ArrayList<String>> stopIndex;

    enum Validation {BAD_START, BAD_DESTINATION, ZERO_STOPS, NO_DIRECT_ROUTE, VALID}

    public static Validation validateTrip(String start, String destination)
    {
        start = start.strip().toLowerCase();
        destination = destination.strip().toLowerCase();

        if(!stopIndex.containsKey(start))
        {
            return Validation.BAD_START;
        }
        else if(!stopIndex.containsKey(destination))
        {
            return Validation.BAD_DESTINATION;
        }
        else if(start.equals(destination))
        {
            return Validation.ZERO_STOPS;
        }
        else if(fastestDirectRoute(start, destination) == null)
        {
            return Validation.NO_DIRECT_ROUTE;
        }
        else
        {
            return Validation.VALID;
        }
    }
    
    public static HashMap<String, ArrayList<String>> buildStopIndex(HashMap<String, ArrayList<Stop>> routes)
    {
        HashMap<String, ArrayList<String>> index = new HashMap<>();

        for(Map.Entry<String, ArrayList<Stop>> entry : routes.entrySet())
        {
            String route = entry.getKey();
            ArrayList<Stop> stops = entry.getValue();
            for(Stop stop : stops)
            {
                String stopName = stop.getName().toLowerCase();
                if(!index.containsKey(stopName))
                {
                    index.put(stopName, new ArrayList<String>());
                }

                if(!index.get(stopName).contains(route))
                {
                    index.get(stopName).add(route);
                }
            }
        }

        return index;
    }

    public static ArrayList<String> routesServing(String stopName)
    {
        stopName = stopName.strip().toLowerCase();
        if(!stopIndex.containsKey(stopName))
        {
            return new ArrayList<String>();
        }

        return stopIndex.get(stopName);
    }

    public static String fastestDirectRoute(String start, String destination)
    {
        ArrayList<String> atStart = routesServing(start);
        ArrayList<String> atDestination = routesServing(destination);
        ArrayList<String> directRouteList = new ArrayList<>();

        for(String routesDest : atDestination)
        {
            if(atStart.contains(routesDest))
            {
                directRouteList.add(routesDest);
            }
        }

        // Returns null when there is no direct route.
        if(directRouteList.isEmpty())
        {
            return null;
        }

        int[] distances = new int[directRouteList.size()];
        for(int i = 0; i < directRouteList.size(); i++)
        {
            ArrayList<Stop> stops = Utility.routes.get(directRouteList.get(i));
            distances[i] = calculateDistance(stops, start, destination);
        }
        int shortestRouteIndex = findShortestDistanceIndexHelper(distances);
        return directRouteList.get(shortestRouteIndex);
    }

    public static int findShortestDistanceIndexHelper(int[] distances)
    {
        int minIndex = 0;
        for(int i = 0; i < distances.length; i++)
        {
            if(distances[i] < distances[minIndex])
            {
                minIndex = i;
            }
        }
        return minIndex;
    }

    public static int calculateDistance(ArrayList<Stop> stops, String start, String destination)
    {
        if(stops == null) 
        {
            System.err.print("[Error] Stops are null.\n");
            return -1;
        }
        else if(stops.isEmpty())
        {
            System.err.print("[Error] Route stop list is empty.\n");
            return -1;
        }
        
        int distance = 0;
        
        int start_pos = Utility.getStopPosition(stops, start);
        if(start_pos == -1)
        {
            System.err.printf("[Error] Stop %s not found.\n", start);
            return -1;
        }

        int destination_pos = Utility.getStopPosition(stops, destination);
        if(destination_pos == -1)
        {
            System.err.printf("[Error] Stop %s not found.\n", destination);
            return -1;
        }

        for(int i = Math.min(start_pos, destination_pos); i < Math.max(start_pos, destination_pos); i++)
        {
            distance += stops.get(i).getDistanceToNext();
        }
        return distance;
    }
    
    public static String tripMessage(Validation validity, String start, String destination)
    {
        return switch(validity)
        {
            case BAD_START -> "Start stop you entered does not exist.";
            case BAD_DESTINATION -> "Destination stop you entered does not exist.";
            case ZERO_STOPS -> "You cannot travel zero stops.";
            case NO_DIRECT_ROUTE -> String.format("No direct route found between %s and %s.", start, destination);
            case VALID -> String.format("Take route %s.", fastestDirectRoute(start, destination));
        };
    }
}
